package com.ecommerce.pcstore.config;

import com.ecommerce.pcstore.model.*;
import com.ecommerce.pcstore.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Зарежда примерни данни при стартиране на приложението */
@Component
public class DataInitializer implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final AddressRepository addressRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;
    private final InventoryRepository inventoryRepository;
    private final DiscountRepository discountRepository;

    public DataInitializer(CustomerRepository customerRepository,
                            AddressRepository addressRepository,
                            CategoryRepository categoryRepository,
                            ProductRepository productRepository,
                            ProductImageRepository productImageRepository,
                            InventoryRepository inventoryRepository,
                            DiscountRepository discountRepository) {
        this.customerRepository = customerRepository;
        this.addressRepository = addressRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.productImageRepository = productImageRepository;
        this.inventoryRepository = inventoryRepository;
        this.discountRepository = discountRepository;
    }

    @Override
    public void run(String... args) {
        // ---------- Потребители ----------
        Customer admin = customerRepository.save(
                new Customer("Администратор", "admin@pcstore.bg", "admin123", Role.ADMIN));

        Customer ivan = customerRepository.save(
                new Customer("Иван Иванов", "ivan@example.com", "1234", Role.CUSTOMER));

        addressRepository.save(new Address("София", "ул. Витоша 15", "1000", ivan));

        // ---------- Категории ----------
        Category components = categoryRepository.save(new Category("Компютърни компоненти"));
        Category peripherals = categoryRepository.save(new Category("Периферни устройства"));

        Category cpuCat = categoryRepository.save(new Category("Процесори (CPU)", components));
        Category mbCat = categoryRepository.save(new Category("Дънни платки", components));
        Category ramCat = categoryRepository.save(new Category("Памет (RAM)", components));
        Category gpuCat = categoryRepository.save(new Category("Видеокарти (GPU)", components));
        Category storageCat = categoryRepository.save(new Category("Твърди дискове / SSD", components));
        Category psuCat = categoryRepository.save(new Category("Захранвания", components));
        Category caseCat = categoryRepository.save(new Category("Кутии", components));
        Category coolingCat = categoryRepository.save(new Category("Охлаждане", components));

        Category monitorCat = categoryRepository.save(new Category("Монитори", peripherals));
        Category keyboardCat = categoryRepository.save(new Category("Клавиатури", peripherals));
        Category mouseCat = categoryRepository.save(new Category("Мишки", peripherals));
        Category headsetCat = categoryRepository.save(new Category("Слушалки", peripherals));

        // ---------- Продукти: процесори и дънни платки (демонстрация на съвместимост по socket) ----------
        createProduct("AMD Ryzen 7 7800X3D", "8-ядрен геймърски процесор с 3D V-Cache технология.",
                new BigDecimal("749.00"), cpuCat, ComponentType.CPU, "AMD", "AM5", 36, 15);

        createProduct("AMD Ryzen 5 7600", "6-ядрен процесор, отлично съотношение цена/производителност.",
                new BigDecimal("389.00"), cpuCat, ComponentType.CPU, "AMD", "AM5", 36, 20);

        createProduct("Intel Core i7-14700K", "20-ядрен високопроизводителен процесор.",
                new BigDecimal("699.00"), cpuCat, ComponentType.CPU, "Intel", "LGA1700", 36, 12);

        createProduct("ASUS ROG Strix B650E-F", "Дънна платка с PCIe 5.0 и DDR5 поддръжка.",
                new BigDecimal("459.00"), mbCat, ComponentType.MOTHERBOARD, "ASUS", "AM5", 36, 10);

        createProduct("MSI MAG B650 Tomahawk", "Надеждна дънна платка от среден клас.",
                new BigDecimal("329.00"), mbCat, ComponentType.MOTHERBOARD, "MSI", "AM5", 24, 14);

        createProduct("Gigabyte Z790 Aorus Elite", "Дънна платка за Intel 13/14-то поколение.",
                new BigDecimal("399.00"), mbCat, ComponentType.MOTHERBOARD, "Gigabyte", "LGA1700", 36, 9);

        // ---------- RAM, GPU, Storage, PSU, Case, Cooling ----------
        createProduct("Kingston FURY Beast 32GB DDR5 6000MHz", "Комплект 2x16GB, оптимизиран за AMD AM5.",
                new BigDecimal("189.00"), ramCat, ComponentType.RAM, "Kingston", "DDR5", 60, 25);

        createProduct("Corsair Vengeance 16GB DDR4 3200MHz", "Класическа DDR4 памет за по-стари платформи.",
                new BigDecimal("89.00"), ramCat, ComponentType.RAM, "Corsair", "DDR4", 60, 30);

        createProduct("NVIDIA GeForce RTX 4070 Super", "Видеокарта за 1440p/4K гейминг.",
                new BigDecimal("1399.00"), gpuCat, ComponentType.GPU, "NVIDIA", null, 36, 7);

        createProduct("AMD Radeon RX 7800 XT", "Мощна видеокарта за гейминг на високи разделителни способности.",
                new BigDecimal("1099.00"), gpuCat, ComponentType.GPU, "AMD", null, 24, 6);

        createProduct("Samsung 990 PRO 2TB NVMe SSD", "Изключително бърз NVMe SSD диск, PCIe 4.0.",
                new BigDecimal("249.00"), storageCat, ComponentType.STORAGE, "Samsung", null, 60, 40);

        createProduct("Seagate Barracuda 2TB HDD", "Стандартен твърд диск за масово съхранение на данни.",
                new BigDecimal("89.00"), storageCat, ComponentType.STORAGE, "Seagate", null, 24, 35);

        createProduct("Corsair RM850x 850W 80+ Gold", "Модулно захранване с висока ефективност.",
                new BigDecimal("239.00"), psuCat, ComponentType.PSU, "Corsair", null, 120, 18);

        createProduct("NZXT H510 Flow", "Компактна кутия с добра вентилация.",
                new BigDecimal("129.00"), caseCat, ComponentType.CASE, "NZXT", null, 24, 20);

        createProduct("Noctua NH-D15", "Висококачествен въздушен охладител за CPU.",
                new BigDecimal("119.00"), coolingCat, ComponentType.COOLING, "Noctua", null, 72, 22);

        // ---------- Периферия ----------
        createProduct("LG UltraGear 27GP850", "27\" 165Hz IPS монитор за гейминг.",
                new BigDecimal("549.00"), monitorCat, ComponentType.MONITOR, "LG", null, 36, 11);

        createProduct("Logitech G Pro X", "Механична геймърска клавиатура с TKL оформление.",
                new BigDecimal("149.00"), keyboardCat, ComponentType.KEYBOARD, "Logitech", null, 24, 30);

        createProduct("Razer DeathAdder V3", "Лека геймърска мишка с оптичен сензор 30000 DPI.",
                new BigDecimal("79.00"), mouseCat, ComponentType.MOUSE, "Razer", null, 24, 45);

        createProduct("SteelSeries Arctis Nova Pro", "Безжични геймърски слушалки с активно шумопотискане.",
                new BigDecimal("349.00"), headsetCat, ComponentType.HEADSET, "SteelSeries", null, 24, 16);

        // ---------- Отстъпки (т. 2.6: минимум 2 различни алгоритъма) ----------
        discountRepository.save(new Discount("WELCOME10", DiscountType.PERCENTAGE, new BigDecimal("10")));
        discountRepository.save(new Discount("SAVE20", DiscountType.FIXED, new BigDecimal("20")));
    }

    private void createProduct(String name, String description, BigDecimal price, Category category,
                                ComponentType type, String brand, String socket, Integer warrantyMonths,
                                int stock) {
        Product product = new Product(name, description, price, category, type, brand, socket, warrantyMonths);
        product = productRepository.save(product);
        productImageRepository.save(new ProductImage("/images/placeholder.png", product));
        inventoryRepository.save(new Inventory(stock, product));
    }
}
