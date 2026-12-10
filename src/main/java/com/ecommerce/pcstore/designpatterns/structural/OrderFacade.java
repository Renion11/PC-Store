package com.ecommerce.pcstore.designpatterns.structural;

import com.ecommerce.pcstore.designpatterns.behavioral.DiscountStrategy;
import com.ecommerce.pcstore.designpatterns.behavioral.OrderSubject;
import com.ecommerce.pcstore.designpatterns.creational.OrderBuilder;
import com.ecommerce.pcstore.designpatterns.creational.PaymentProcessor;
import com.ecommerce.pcstore.designpatterns.creational.PaymentProcessorFactory;
import com.ecommerce.pcstore.model.*;
import com.ecommerce.pcstore.repository.OrderRepository;
import com.ecommerce.pcstore.repository.ShipmentRepository;
import com.ecommerce.pcstore.service.CartService;
import com.ecommerce.pcstore.service.DiscountService;
import com.ecommerce.pcstore.service.InventoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

/** FACADE (Structural pattern) */
@Service
public class OrderFacade {

    private final CartService cartService;
    private final InventoryService inventoryService;
    private final DiscountService discountService;
    private final PaymentProcessorFactory paymentProcessorFactory;
    private final OrderSubject orderSubject;
    private final OrderRepository orderRepository;
    private final ShipmentRepository shipmentRepository;

    public OrderFacade(CartService cartService,
                        InventoryService inventoryService,
                        DiscountService discountService,
                        PaymentProcessorFactory paymentProcessorFactory,
                        OrderSubject orderSubject,
                        OrderRepository orderRepository,
                        ShipmentRepository shipmentRepository) {
        this.cartService = cartService;
        this.inventoryService = inventoryService;
        this.discountService = discountService;
        this.paymentProcessorFactory = paymentProcessorFactory;
        this.orderSubject = orderSubject;
        this.orderRepository = orderRepository;
        this.shipmentRepository = shipmentRepository;
    }

    @Transactional
    public Order checkout(Customer customer, Cart cart, Address shippingAddress,
                           String discountCode, PaymentMethod paymentMethod) {

        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("Количката е празна");
        }

        // Проверка на наличности преди завършване на поръчка (т. 2.3 / 2.7)
        for (CartItem item : cart.getItems()) {
            if (!inventoryService.isAvailable(item.getProduct(), item.getQuantity())) {
                throw new IllegalStateException("Няма достатъчна наличност от " + item.getProduct().getName());
            }
        }

        // BUILDER: сглобяваме поръчката от съдържанието на количката
        OrderBuilder builder = OrderBuilder.newOrder()
                .forCustomer(customer)
                .shippingTo(shippingAddress);
        for (CartItem item : cart.getItems()) {
            builder.addItem(item.getProduct(), item.getQuantity());
        }

        // STRATEGY: прилагаме отстъпка (ако кодът е валиден) върху междинната сума
        BigDecimal subtotal = cartService.calculateSubtotal(cart);
        Discount discount = discountService.findActiveByCode(discountCode).orElse(null);
        DiscountStrategy strategy = discountService.toStrategy(discount);
        BigDecimal finalTotal = strategy.apply(subtotal);

        if (discount != null) {
            builder.withDiscount(discount);
        }
        Order order = orderRepository.save(builder.withTotal(finalTotal).build());

        // Намаляваме наличностите за всеки поръчан продукт
        for (CartItem item : cart.getItems()) {
            inventoryService.reserve(item.getProduct(), item.getQuantity());
        }

        // FACTORY METHOD (+ ADAPTER зад него, за CARD): обработка на плащането
        PaymentProcessor processor = paymentProcessorFactory.getProcessor(paymentMethod);
        processor.process(order);
        order.setStatus(order.getPayment().getStatus() == PaymentStatus.COMPLETED
                ? OrderStatus.PAID : OrderStatus.CREATED);

        // Създаваме доставка с проследяващ номер
        Shipment shipment = new Shipment("TRK-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase(),
                ShipmentStatus.PENDING, order);
        order.setShipment(shipment);
        shipmentRepository.save(shipment);
        order = orderRepository.save(order);

        // OBSERVER: известяваме за създадената поръчка
        orderSubject.notifyStatusChanged(order);

        cartService.clear(cart);
        return order;
    }
}
