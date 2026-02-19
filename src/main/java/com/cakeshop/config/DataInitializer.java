package com.cakeshop.config;

import com.cakeshop.entity.*;
import com.cakeshop.enums.AddonCategory;
import com.cakeshop.enums.UserRole;
import com.cakeshop.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

        private final UserRepository userRepository;
        private final CategoryRepository categoryRepository;
        private final FlavorRepository flavorRepository;
        private final OccasionRepository occasionRepository;
        private final AddonRepository addonRepository;
        private final CakeRepository cakeRepository;
        private final CakeVariantRepository cakeVariantRepository;
        private final PasswordEncoder passwordEncoder;

        @Override
        @Transactional
        public void run(String... args) throws Exception {
                if (userRepository.count() == 0) {
                        log.info("========================================");
                        log.info("Initializing seed data...");
                        log.info("========================================");
                        initUsers();
                        initCategories();
                        initFlavors();
                        initOccasions();
                        initAddons();
                        initCakes();
                        log.info("========================================");
                        log.info("Seed data initialization complete!");
                        log.info("========================================");
                }
        }

        private void initUsers() {
                User admin = User.builder()
                                .email("admin@cakeshop.com")
                                .password(passwordEncoder.encode("admin123"))
                                .firstName("Admin")
                                .lastName("User")
                                .phone("9876543210")
                                .role(UserRole.ADMIN)
                                .enabled(true)
                                .build();
                userRepository.save(admin);

                User customer = User.builder()
                                .email("customer@example.com")
                                .password(passwordEncoder.encode("customer123"))
                                .firstName("John")
                                .lastName("Doe")
                                .phone("9876543211")
                                .role(UserRole.CUSTOMER)
                                .enabled(true)
                                .build();
                userRepository.save(customer);

                log.info("✓ Created 2 users (admin, customer)");
        }

        private void initCategories() {
                List<Category> categories = List.of(
                                Category.builder()
                                                .name("Birthday Cakes")
                                                .description("Celebrate with our special birthday cakes designed for memorable celebrations")
                                                .imageUrl("https://images.unsplash.com/photo-1558636508-e0db3814bd1d?w=400")
                                                .active(true).build(),
                                Category.builder()
                                                .name("Wedding Cakes")
                                                .description("Elegant multi-tiered cakes for your special day")
                                                .imageUrl("https://images.unsplash.com/photo-1535254973040-607b474cb50d?w=400")
                                                .active(true).build(),
                                Category.builder()
                                                .name("Anniversary Cakes")
                                                .description("Celebrate love milestones with our romantic anniversary cakes")
                                                .imageUrl("https://images.unsplash.com/photo-1621303837174-89787a7d4729?w=400")
                                                .active(true).build(),
                                Category.builder()
                                                .name("Photo Cakes")
                                                .description("Custom photo printed cakes for personalized celebrations")
                                                .imageUrl("https://images.unsplash.com/photo-1588195538326-c5b1e9f80a1b?w=400")
                                                .active(true).build(),
                                Category.builder()
                                                .name("Theme Cakes")
                                                .description("Character and themed cakes for kids and adults")
                                                .imageUrl("https://images.unsplash.com/photo-1535141192574-5d4897c12636?w=400")
                                                .active(true).build(),
                                Category.builder()
                                                .name("Cupcakes")
                                                .description("Delicious bite-sized cupcakes perfect for any occasion")
                                                .imageUrl("https://images.unsplash.com/photo-1486427944544-d2c6128c5d51?w=400")
                                                .active(true).build(),
                                Category.builder()
                                                .name("Cheesecakes")
                                                .description("Creamy and rich cheesecakes in various flavors")
                                                .imageUrl("https://images.unsplash.com/photo-1524351199678-941a58a3df50?w=400")
                                                .active(true).build(),
                                Category.builder()
                                                .name("Jar Cakes")
                                                .description("Delightful layered cakes served in mason jars")
                                                .imageUrl("https://images.unsplash.com/photo-1563729784474-d77dbb933a9e?w=400")
                                                .active(true).build(),
                                Category.builder()
                                                .name("Pastries")
                                                .description("Fresh baked pastries and desserts")
                                                .imageUrl("https://images.unsplash.com/photo-1509365465985-25d11c17e812?w=400")
                                                .active(true).build());
                categoryRepository.saveAll(categories);
                log.info("✓ Created {} categories", categories.size());
        }

        private void initFlavors() {
                List<Flavor> flavors = List.of(
                                Flavor.builder()
                                                .name("Chocolate")
                                                .description("Rich and decadent chocolate made from premium cocoa")
                                                .imageUrl("https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=400")
                                                .active(true).build(),
                                Flavor.builder()
                                                .name("Vanilla")
                                                .description("Classic Madagascar vanilla with creamy undertones")
                                                .imageUrl("https://images.unsplash.com/photo-1464349095431-e9a21285b5f3?w=400")
                                                .active(true).build(),
                                Flavor.builder()
                                                .name("Strawberry")
                                                .description("Fresh strawberry flavor with real fruit pieces")
                                                .imageUrl("https://images.unsplash.com/photo-1565958011703-44f9829ba187?w=400")
                                                .active(true).build(),
                                Flavor.builder()
                                                .name("Red Velvet")
                                                .description("Luxurious red velvet with cream cheese frosting")
                                                .imageUrl("https://images.unsplash.com/photo-1586788680434-30d324b2d46f?w=400")
                                                .active(true).build(),
                                Flavor.builder()
                                                .name("Butterscotch")
                                                .description("Sweet caramelized butterscotch flavor")
                                                .imageUrl("https://images.unsplash.com/photo-1606890737304-57a1ca8a5b62?w=400")
                                                .active(true).build(),
                                Flavor.builder()
                                                .name("Black Forest")
                                                .description("Classic German chocolate cake with cherries and cream")
                                                .imageUrl("https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=400")
                                                .active(true).build(),
                                Flavor.builder()
                                                .name("Pineapple")
                                                .description("Tangy tropical pineapple flavor")
                                                .imageUrl("https://images.unsplash.com/photo-1550317138-10000687a72b?w=400")
                                                .active(true).build(),
                                Flavor.builder()
                                                .name("Mango")
                                                .description("Fresh Alphonso mango flavor")
                                                .imageUrl("https://images.unsplash.com/photo-1519915028121-7d3463d20b13?w=400")
                                                .active(true).build(),
                                Flavor.builder()
                                                .name("Coffee")
                                                .description("Rich espresso coffee flavor")
                                                .imageUrl("https://images.unsplash.com/photo-1511920170033-f8396924c348?w=400")
                                                .active(true).build(),
                                Flavor.builder()
                                                .name("Blueberry")
                                                .description("Fresh wild blueberry flavor")
                                                .imageUrl("https://images.unsplash.com/photo-1464305795204-6f5bbfc7fb81?w=400")
                                                .active(true).build(),
                                Flavor.builder()
                                                .name("Caramel")
                                                .description("Smooth salted caramel flavor")
                                                .imageUrl("https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=400")
                                                .active(true).build(),
                                Flavor.builder()
                                                .name("Oreo")
                                                .description("Cookies and cream Oreo flavor")
                                                .imageUrl("https://images.unsplash.com/photo-1559620192-032c4bc4674e?w=400")
                                                .active(true).build());
                flavorRepository.saveAll(flavors);
                log.info("✓ Created {} flavors", flavors.size());
        }

        private void initOccasions() {
                List<Occasion> occasions = List.of(
                                Occasion.builder()
                                                .name("Birthday")
                                                .description("Birthday celebrations for all ages")
                                                .imageUrl("https://images.unsplash.com/photo-1530103862676-de8c9debad1d?w=400")
                                                .active(true).build(),
                                Occasion.builder()
                                                .name("Wedding")
                                                .description("Wedding ceremonies and receptions")
                                                .imageUrl("https://images.unsplash.com/photo-1519225421980-715cb0215aed?w=400")
                                                .active(true).build(),
                                Occasion.builder()
                                                .name("Anniversary")
                                                .description("Anniversary celebrations")
                                                .imageUrl("https://images.unsplash.com/photo-1518199266791-5375a83190b7?w=400")
                                                .active(true).build(),
                                Occasion.builder()
                                                .name("Valentine's Day")
                                                .description("Express love on Valentine's Day")
                                                .imageUrl("https://images.unsplash.com/photo-1518199266791-5375a83190b7?w=400")
                                                .active(true).build(),
                                Occasion.builder()
                                                .name("Mother's Day")
                                                .description("Honor mothers with special cakes")
                                                .imageUrl("https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=400")
                                                .active(true).build(),
                                Occasion.builder()
                                                .name("Father's Day")
                                                .description("Celebrate fathers with delicious cakes")
                                                .imageUrl("https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=400")
                                                .active(true).build(),
                                Occasion.builder()
                                                .name("Christmas")
                                                .description("Festive Christmas celebrations")
                                                .imageUrl("https://images.unsplash.com/photo-1481391319762-47dff72954d9?w=400")
                                                .active(true).build(),
                                Occasion.builder()
                                                .name("New Year")
                                                .description("Ring in the New Year with style")
                                                .imageUrl("https://images.unsplash.com/photo-1467810563316-b5476525c0f9?w=400")
                                                .active(true).build(),
                                Occasion.builder()
                                                .name("Diwali")
                                                .description("Festival of lights celebration")
                                                .imageUrl("https://images.unsplash.com/photo-1605000797499-95a51c5269ae?w=400")
                                                .active(true).build(),
                                Occasion.builder()
                                                .name("Holi")
                                                .description("Festival of colors celebration")
                                                .imageUrl("https://images.unsplash.com/photo-1576398289164-c48dc021b4e1?w=400")
                                                .active(true).build());
                occasionRepository.saveAll(occasions);
                log.info("✓ Created {} occasions", occasions.size());
        }

        private void initAddons() {
                List<Addon> addons = List.of(
                                // Candles
                                Addon.builder()
                                                .name("Birthday Candles (Pack of 10)")
                                                .description("Colorful birthday candles for celebrations")
                                                .price(BigDecimal.valueOf(49))
                                                .imageUrl("https://images.unsplash.com/photo-1513151233558-d860c5398176?w=400")
                                                .category(AddonCategory.CANDLES)
                                                .active(true).build(),
                                Addon.builder()
                                                .name("Number Candle (0-9)")
                                                .description("Single number candle for age display")
                                                .price(BigDecimal.valueOf(99))
                                                .imageUrl("https://images.unsplash.com/photo-1513151233558-d860c5398176?w=400")
                                                .category(AddonCategory.CANDLES)
                                                .active(true).build(),
                                Addon.builder()
                                                .name("Sparkler Candles (Pack of 5)")
                                                .description("Sparkling fountain candles for dramatic effect")
                                                .price(BigDecimal.valueOf(149))
                                                .imageUrl("https://images.unsplash.com/photo-1513151233558-d860c5398176?w=400")
                                                .category(AddonCategory.CANDLES)
                                                .active(true).build(),

                                // Flowers
                                Addon.builder()
                                                .name("Red Rose Bouquet (12 Roses)")
                                                .description("Fresh red roses arranged beautifully")
                                                .price(BigDecimal.valueOf(599))
                                                .imageUrl("https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=400")
                                                .category(AddonCategory.FLOWERS)
                                                .active(true).build(),
                                Addon.builder()
                                                .name("Mixed Flower Bouquet")
                                                .description("Assorted seasonal flowers")
                                                .price(BigDecimal.valueOf(399))
                                                .imageUrl("https://images.unsplash.com/photo-1487530811176-3780de880c2d?w=400")
                                                .category(AddonCategory.FLOWERS)
                                                .active(true).build(),
                                Addon.builder()
                                                .name("Orchid Arrangement")
                                                .description("Elegant orchid flower arrangement")
                                                .price(BigDecimal.valueOf(799))
                                                .imageUrl("https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=400")
                                                .category(AddonCategory.FLOWERS)
                                                .active(true).build(),

                                // Balloons
                                Addon.builder()
                                                .name("Happy Birthday Balloon Bunch")
                                                .description("10 colorful balloons with Happy Birthday message")
                                                .price(BigDecimal.valueOf(249))
                                                .imageUrl("https://images.unsplash.com/photo-1530103862676-de8c9debad1d?w=400")
                                                .category(AddonCategory.BALLOONS)
                                                .active(true).build(),
                                Addon.builder()
                                                .name("Heart Shaped Balloons (Pack of 5)")
                                                .description("Red heart shaped foil balloons")
                                                .price(BigDecimal.valueOf(199))
                                                .imageUrl("https://images.unsplash.com/photo-1530103862676-de8c9debad1d?w=400")
                                                .category(AddonCategory.BALLOONS)
                                                .active(true).build(),
                                Addon.builder()
                                                .name("Number Foil Balloon")
                                                .description("Large gold foil number balloon")
                                                .price(BigDecimal.valueOf(149))
                                                .imageUrl("https://images.unsplash.com/photo-1530103862676-de8c9debad1d?w=400")
                                                .category(AddonCategory.BALLOONS)
                                                .active(true).build(),

                                // Greeting Cards
                                Addon.builder()
                                                .name("Birthday Greeting Card")
                                                .description("Personalized birthday greeting card")
                                                .price(BigDecimal.valueOf(49))
                                                .imageUrl("https://images.unsplash.com/photo-1549465220-1a8b9238cd48?w=400")
                                                .category(AddonCategory.GREETING_CARDS)
                                                .active(true).build(),
                                Addon.builder()
                                                .name("Love Greeting Card")
                                                .description("Romantic greeting card with custom message")
                                                .price(BigDecimal.valueOf(59))
                                                .imageUrl("https://images.unsplash.com/photo-1549465220-1a8b9238cd48?w=400")
                                                .category(AddonCategory.GREETING_CARDS)
                                                .active(true).build(),

                                // Chocolates
                                Addon.builder()
                                                .name("Ferrero Rocher Box (16 pcs)")
                                                .description("Premium Ferrero Rocher chocolates")
                                                .price(BigDecimal.valueOf(549))
                                                .imageUrl("https://images.unsplash.com/photo-1549007994-cb92caebd54b?w=400")
                                                .category(AddonCategory.CHOCOLATES)
                                                .active(true).build(),
                                Addon.builder()
                                                .name("Assorted Chocolate Box")
                                                .description("Mixed premium chocolates")
                                                .price(BigDecimal.valueOf(399))
                                                .imageUrl("https://images.unsplash.com/photo-1549007994-cb92caebd54b?w=400")
                                                .category(AddonCategory.CHOCOLATES)
                                                .active(true).build(),
                                Addon.builder()
                                                .name("Dairy Milk Silk Basket")
                                                .description("Basket of assorted Dairy Milk Silk chocolates")
                                                .price(BigDecimal.valueOf(299))
                                                .imageUrl("https://images.unsplash.com/photo-1549007994-cb92caebd54b?w=400")
                                                .category(AddonCategory.CHOCOLATES)
                                                .active(true).build(),

                                // Toys
                                Addon.builder()
                                                .name("Teddy Bear (12 inch)")
                                                .description("Soft and cuddly teddy bear")
                                                .price(BigDecimal.valueOf(399))
                                                .imageUrl("https://images.unsplash.com/photo-1558679908-541bcf1249ff?w=400")
                                                .category(AddonCategory.TOYS)
                                                .active(true).build(),
                                Addon.builder()
                                                .name("Giant Teddy Bear (24 inch)")
                                                .description("Large premium teddy bear")
                                                .price(BigDecimal.valueOf(899))
                                                .imageUrl("https://images.unsplash.com/photo-1558679908-541bcf1249ff?w=400")
                                                .category(AddonCategory.TOYS)
                                                .active(true).build(),

                                // Gift Wrap
                                Addon.builder()
                                                .name("Premium Gift Wrapping")
                                                .description("Elegant gift wrapping with ribbon")
                                                .price(BigDecimal.valueOf(79))
                                                .imageUrl("https://images.unsplash.com/photo-1549465220-1a8b9238cd48?w=400")
                                                .category(AddonCategory.GIFT_WRAP)
                                                .active(true).build());
                addonRepository.saveAll(addons);
                log.info("✓ Created {} addons", addons.size());
        }

        private void initCakes() {
                // Get all reference data
                Map<String, Category> categories = new HashMap<>();
                categoryRepository.findAll().forEach(c -> categories.put(c.getName(), c));

                Map<String, Flavor> flavors = new HashMap<>();
                flavorRepository.findAll().forEach(f -> flavors.put(f.getName(), f));

                Map<String, Occasion> occasions = new HashMap<>();
                occasionRepository.findAll().forEach(o -> occasions.put(o.getName(), o));

                Set<Addon> allAddons = new HashSet<>(addonRepository.findAll());

                // Create cakes
                List<CakeData> cakeDataList = List.of(
                                // Chocolate Cakes
                                new CakeData("CAKE-001", "Chocolate Truffle Delight",
                                                "Rich and decadent chocolate truffle cake layered with Belgian chocolate ganache",
                                                "Belgian Chocolate, Fresh Cream, Cocoa Powder, Eggs, Flour, Sugar",
                                                BigDecimal.valueOf(599), "Birthday Cakes", "Chocolate",
                                                List.of("Birthday", "Anniversary"), 4.8, 156,
                                                "https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=400",
                                                false, false, false, false),

                                new CakeData("CAKE-002", "Death by Chocolate",
                                                "Triple layer chocolate cake with chocolate chips and fudge topping",
                                                "Dark Chocolate, Chocolate Chips, Fudge, Cream, Flour, Sugar",
                                                BigDecimal.valueOf(749), "Birthday Cakes", "Chocolate",
                                                List.of("Birthday"), 4.9, 203,
                                                "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=400",
                                                false, false, false, false),

                                // Vanilla Cakes
                                new CakeData("CAKE-003", "Classic Vanilla Dream",
                                                "Light and fluffy vanilla sponge with buttercream frosting",
                                                "Madagascar Vanilla, Butter, Eggs, Flour, Sugar, Milk",
                                                BigDecimal.valueOf(499), "Birthday Cakes", "Vanilla",
                                                List.of("Birthday", "Anniversary"), 4.5, 89,
                                                "https://images.unsplash.com/photo-1464349095431-e9a21285b5f3?w=400",
                                                true, false, false, false),

                                new CakeData("CAKE-004", "Vanilla Bean Supreme",
                                                "Premium vanilla cake with real vanilla bean specks and white chocolate drizzle",
                                                "Vanilla Beans, White Chocolate, Cream, Eggs, Flour",
                                                BigDecimal.valueOf(649), "Wedding Cakes", "Vanilla",
                                                List.of("Wedding", "Anniversary"), 4.7, 67,
                                                "https://images.unsplash.com/photo-1535254973040-607b474cb50d?w=400",
                                                true, false, false, false),

                                // Red Velvet
                                new CakeData("CAKE-005", "Red Velvet Romance",
                                                "Luxurious red velvet with cream cheese frosting and red velvet crumbs",
                                                "Cocoa, Buttermilk, Cream Cheese, Red Food Color, Flour",
                                                BigDecimal.valueOf(699), "Anniversary Cakes", "Red Velvet",
                                                List.of("Anniversary", "Valentine's Day"), 4.9, 234,
                                                "https://images.unsplash.com/photo-1586788680434-30d324b2d46f?w=400",
                                                false, false, false, false),

                                new CakeData("CAKE-006", "Red Velvet Heart",
                                                "Heart-shaped red velvet cake perfect for romantic occasions",
                                                "Cocoa, Cream Cheese, Buttermilk, Flour, Sugar",
                                                BigDecimal.valueOf(799), "Anniversary Cakes", "Red Velvet",
                                                List.of("Valentine's Day", "Anniversary"), 4.8, 178,
                                                "https://images.unsplash.com/photo-1621303837174-89787a7d4729?w=400",
                                                false, false, false, false),

                                // Black Forest
                                new CakeData("CAKE-007", "Classic Black Forest",
                                                "Traditional German Black Forest cake with cherries and whipped cream",
                                                "Dark Chocolate, Cherries, Whipped Cream, Kirsch, Flour",
                                                BigDecimal.valueOf(649), "Birthday Cakes", "Black Forest",
                                                List.of("Birthday", "Christmas"), 4.6, 145,
                                                "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=400",
                                                false, false, false, false),

                                // Butterscotch
                                new CakeData("CAKE-008", "Butterscotch Bliss",
                                                "Caramelized butterscotch cake with praline crunch and caramel drizzle",
                                                "Butterscotch, Praline, Caramel, Cream, Flour, Sugar",
                                                BigDecimal.valueOf(549), "Birthday Cakes", "Butterscotch",
                                                List.of("Birthday"), 4.4, 98,
                                                "https://images.unsplash.com/photo-1606890737304-57a1ca8a5b62?w=400",
                                                true, false, false, false),

                                // Fruit Cakes
                                new CakeData("CAKE-009", "Pineapple Paradise",
                                                "Tropical pineapple cake with caramelized pineapple topping",
                                                "Pineapple, Cream, Cherries, Flour, Sugar",
                                                BigDecimal.valueOf(499), "Birthday Cakes", "Pineapple",
                                                List.of("Birthday", "Mother's Day"), 4.3, 76,
                                                "https://images.unsplash.com/photo-1550317138-10000687a72b?w=400",
                                                true, false, false, false),

                                new CakeData("CAKE-010", "Mango Delight",
                                                "Fresh Alphonso mango cake with mango cream and mango chunks",
                                                "Alphonso Mango, Fresh Cream, Flour, Sugar",
                                                BigDecimal.valueOf(599), "Theme Cakes", "Mango",
                                                List.of("Birthday", "Mother's Day"), 4.5, 112,
                                                "https://images.unsplash.com/photo-1519915028121-7d3463d20b13?w=400",
                                                true, true, false, false),

                                new CakeData("CAKE-011", "Strawberry Sensation",
                                                "Fresh strawberry cake with strawberry cream and fresh strawberry topping",
                                                "Fresh Strawberries, Cream, Flour, Sugar",
                                                BigDecimal.valueOf(549), "Birthday Cakes", "Strawberry",
                                                List.of("Birthday", "Valentine's Day"), 4.6, 134,
                                                "https://images.unsplash.com/photo-1565958011703-44f9829ba187?w=400",
                                                true, false, false, false),

                                // Coffee Cake
                                new CakeData("CAKE-012", "Mocha Madness",
                                                "Rich espresso coffee cake with coffee cream and chocolate shavings",
                                                "Espresso, Chocolate, Cream, Flour, Sugar",
                                                BigDecimal.valueOf(649), "Theme Cakes", "Coffee",
                                                List.of("Birthday", "Father's Day"), 4.7, 89,
                                                "https://images.unsplash.com/photo-1511920170033-f8396924c348?w=400",
                                                false, false, false, false),

                                // Cheesecakes
                                new CakeData("CAKE-013", "New York Cheesecake",
                                                "Classic creamy New York style cheesecake with graham cracker crust",
                                                "Cream Cheese, Sour Cream, Graham Crackers, Eggs, Sugar",
                                                BigDecimal.valueOf(699), "Cheesecakes", "Vanilla",
                                                List.of("Birthday", "Anniversary"), 4.8, 167,
                                                "https://images.unsplash.com/photo-1524351199678-941a58a3df50?w=400",
                                                true, false, false, false),

                                new CakeData("CAKE-014", "Blueberry Cheesecake",
                                                "Creamy cheesecake topped with fresh blueberry compote",
                                                "Cream Cheese, Blueberries, Graham Crackers, Sugar",
                                                BigDecimal.valueOf(749), "Cheesecakes", "Blueberry",
                                                List.of("Birthday"), 4.6, 98,
                                                "https://images.unsplash.com/photo-1464305795204-6f5bbfc7fb81?w=400",
                                                true, false, false, false),

                                // Wedding Cakes
                                new CakeData("CAKE-015", "Royal Wedding Elegance",
                                                "Three-tier vanilla cake with fondant and edible flowers",
                                                "Vanilla, Fondant, Edible Flowers, Buttercream",
                                                BigDecimal.valueOf(2499), "Wedding Cakes", "Vanilla",
                                                List.of("Wedding"), 4.9, 45,
                                                "https://images.unsplash.com/photo-1535254973040-607b474cb50d?w=400",
                                                true, false, false, false),

                                new CakeData("CAKE-016", "Chocolate Wedding Tower",
                                                "Four-tier chocolate cake with chocolate ganache and gold accents",
                                                "Belgian Chocolate, Ganache, Fondant, Gold Dust",
                                                BigDecimal.valueOf(2999), "Wedding Cakes", "Chocolate",
                                                List.of("Wedding"), 4.9, 38,
                                                "https://images.unsplash.com/photo-1519225421980-715cb0215aed?w=400",
                                                false, false, false, false),

                                // Cupcakes
                                new CakeData("CAKE-017", "Chocolate Cupcakes (Box of 6)",
                                                "Rich chocolate cupcakes with chocolate buttercream",
                                                "Chocolate, Buttercream, Flour, Sugar",
                                                BigDecimal.valueOf(349), "Cupcakes", "Chocolate",
                                                List.of("Birthday"), 4.5, 234,
                                                "https://images.unsplash.com/photo-1486427944544-d2c6128c5d51?w=400",
                                                false, false, false, false),

                                new CakeData("CAKE-018", "Red Velvet Cupcakes (Box of 6)",
                                                "Mini red velvet cupcakes with cream cheese frosting",
                                                "Red Velvet, Cream Cheese, Flour, Sugar",
                                                BigDecimal.valueOf(399), "Cupcakes", "Red Velvet",
                                                List.of("Birthday", "Valentine's Day"), 4.7, 178,
                                                "https://images.unsplash.com/photo-1486427944544-d2c6128c5d51?w=400",
                                                false, false, false, false),

                                // Special Diet
                                new CakeData("CAKE-019", "Vegan Chocolate Cake",
                                                "100% vegan chocolate cake made with plant-based ingredients",
                                                "Cocoa, Almond Milk, Coconut Oil, Flour, Sugar",
                                                BigDecimal.valueOf(699), "Theme Cakes", "Chocolate",
                                                List.of("Birthday"), 4.4, 67,
                                                "https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=400",
                                                true, true, false, false),

                                new CakeData("CAKE-020", "Sugar-Free Vanilla",
                                                "Diabetic-friendly vanilla cake with stevia sweetener",
                                                "Vanilla, Stevia, Almond Flour, Eggs, Cream",
                                                BigDecimal.valueOf(649), "Theme Cakes", "Vanilla",
                                                List.of("Birthday"), 4.2, 45,
                                                "https://images.unsplash.com/photo-1464349095431-e9a21285b5f3?w=400",
                                                true, false, false, true),

                                // Oreo
                                new CakeData("CAKE-021", "Oreo Cookie Crunch",
                                                "Layers of chocolate cake with Oreo cream and cookie crumbles",
                                                "Oreo Cookies, Chocolate, Cream, Flour, Sugar",
                                                BigDecimal.valueOf(649), "Birthday Cakes", "Oreo",
                                                List.of("Birthday"), 4.8, 189,
                                                "https://images.unsplash.com/photo-1559620192-032c4bc4674e?w=400",
                                                false, false, false, false));

                int cakeCount = 0;
                for (CakeData data : cakeDataList) {
                        Category category = categories.get(data.categoryName);
                        Flavor flavor = flavors.get(data.flavorName);

                        Set<Occasion> cakeOccasions = new HashSet<>();
                        for (String occasionName : data.occasionNames) {
                                Occasion occasion = occasions.get(occasionName);
                                if (occasion != null) {
                                        cakeOccasions.add(occasion);
                                }
                        }

                        Cake cake = Cake.builder()
                                        .sku(data.sku)
                                        .name(data.name)
                                        .description(data.description)
                                        .ingredients(data.ingredients)
                                        .basePrice(data.basePrice)
                                        .imageUrl(data.imageUrl)
                                        .category(category)
                                        .primaryFlavor(flavor)
                                        .occasions(cakeOccasions)
                                        .availableAddons(allAddons)
                                        .eggless(data.eggless)
                                        .vegan(data.vegan)
                                        .glutenFree(data.glutenFree)
                                        .sugarFree(data.sugarFree)
                                        .minServings(4)
                                        .maxServings(30)
                                        .averageRating(data.rating)
                                        .reviewCount(data.reviewCount)
                                        .active(true)
                                        .build();

                        cake = cakeRepository.save(cake);
                        createVariants(cake);
                        cakeCount++;
                }

                log.info("✓ Created {} cakes with variants", cakeCount);
        }

        private void createVariants(Cake cake) {
                List<CakeVariant> variants = List.of(
                                CakeVariant.builder()
                                                .cake(cake)
                                                .size("0.5 KG")
                                                .price(cake.getBasePrice())
                                                .servings(4).build(),
                                CakeVariant.builder()
                                                .cake(cake)
                                                .size("1 KG")
                                                .price(cake.getBasePrice().multiply(BigDecimal.valueOf(1.8)))
                                                .servings(8).build(),
                                CakeVariant.builder()
                                                .cake(cake)
                                                .size("1.5 KG")
                                                .price(cake.getBasePrice().multiply(BigDecimal.valueOf(2.5)))
                                                .servings(12).build(),
                                CakeVariant.builder()
                                                .cake(cake)
                                                .size("2 KG")
                                                .price(cake.getBasePrice().multiply(BigDecimal.valueOf(3.2)))
                                                .servings(16).build());
                cakeVariantRepository.saveAll(variants);
        }

        // Helper record for cake data
        private record CakeData(
                        String sku,
                        String name,
                        String description,
                        String ingredients,
                        BigDecimal basePrice,
                        String categoryName,
                        String flavorName,
                        List<String> occasionNames,
                        double rating,
                        int reviewCount,
                        String imageUrl,
                        boolean eggless,
                        boolean vegan,
                        boolean glutenFree,
                        boolean sugarFree) {
        }
}
