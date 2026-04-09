package com.foodbook.config;

import com.foodbook.model.entity.*;
import com.foodbook.model.enums.DiscountType;
import com.foodbook.model.enums.PriceRange;
import com.foodbook.model.enums.Role;
import com.foodbook.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initDatabase(
            UserRepository userRepository,
            RestaurantRepository restaurantRepository,
            CategoryRepository categoryRepository,
            MenuItemRepository menuItemRepository,
            PromoCodeRepository promoCodeRepository) {

        return args -> {
            User customer = userRepository.save(User.builder()
                    .email("john@example.com")
                    .password(passwordEncoder.encode("password123"))
                    .firstName("John")
                    .lastName("Doe")
                    .phone("+1234567890")
                    .role(Role.CUSTOMER)
                    .isActive(true)
                    .build());

            User owner1 = userRepository.save(User.builder()
                    .email("owner1@restaurant.com")
                    .password(passwordEncoder.encode("password123"))
                    .firstName("Mario")
                    .lastName("Rossi")
                    .phone("+1234567891")
                    .role(Role.RESTAURANT_OWNER)
                    .isActive(true)
                    .build());

            User owner2 = userRepository.save(User.builder()
                    .email("owner2@restaurant.com")
                    .password(passwordEncoder.encode("password123"))
                    .firstName("Priya")
                    .lastName("Sharma")
                    .phone("+1234567892")
                    .role(Role.RESTAURANT_OWNER)
                    .isActive(true)
                    .build());

            Restaurant r1 = restaurantRepository.save(Restaurant.builder()
                    .owner(owner1)
                    .name("Bella Italia")
                    .description("Authentic Italian cuisine with fresh ingredients and traditional recipes from Naples.")
                    .cuisineType("Italian")
                    .address("123 Main Street")
                    .city("New York")
                    .latitude(40.7128)
                    .longitude(-74.0060)
                    .phone("+1-212-555-0101")
                    .email("info@bellaitalia.com")
                    .rating(4.5)
                    .ratingCount(234)
                    .priceRange(PriceRange.MODERATE)
                    .deliveryTimeMinutes(35)
                    .deliveryFee(2.99)
                    .minOrderAmount(15.0)
                    .isActive(true)
                    .imageUrl("https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=800")
                    .openingTime("11:00")
                    .closingTime("22:00")
                    .build());

            Category cat1 = categoryRepository.save(Category.builder()
                    .restaurant(r1)
                    .name("Appetizers")
                    .description("Start your meal right")
                    .displayOrder(1)
                    .isActive(true)
                    .build());

            Category cat2 = categoryRepository.save(Category.builder()
                    .restaurant(r1)
                    .name("Pasta")
                    .description("Fresh handmade pasta")
                    .displayOrder(2)
                    .isActive(true)
                    .build());

            Category cat3 = categoryRepository.save(Category.builder()
                    .restaurant(r1)
                    .name("Pizza")
                    .description("Wood-fired perfection")
                    .displayOrder(3)
                    .isActive(true)
                    .build());

            Category cat4 = categoryRepository.save(Category.builder()
                    .restaurant(r1)
                    .name("Desserts")
                    .description("Sweet endings")
                    .displayOrder(4)
                    .isActive(true)
                    .build());

            menuItemRepository.saveAll(Arrays.asList(
                    MenuItem.builder().category(cat1).name("Bruschetta").description("Toasted bread with tomatoes, garlic, and basil").price(8.99).imageUrl("https://images.unsplash.com/photo-1572695157366-5e585ab2b69f?w=400").isVeg(true).isAvailable(true).rating(4.3).ratingCount(89).prepTimeMinutes(10).build(),
                    MenuItem.builder().category(cat1).name("Caprese Salad").description("Fresh mozzarella, tomatoes, and basil").price(12.99).imageUrl("https://images.unsplash.com/photo-1608897013039-887f21d8c804?w=400").isVeg(true).isAvailable(true).rating(4.5).ratingCount(67).prepTimeMinutes(8).build(),
                    MenuItem.builder().category(cat1).name("Garlic Bread").description("Crispy bread with garlic butter").price(5.99).imageUrl("https://images.unsplash.com/photo-1619535860434-ba1d8fa12536?w=400").isVeg(true).isAvailable(true).rating(4.2).ratingCount(112).prepTimeMinutes(5).build(),
                    MenuItem.builder().category(cat2).name("Spaghetti Carbonara").description("Classic Roman pasta with eggs, pecorino, guanciale").price(16.99).imageUrl("https://images.unsplash.com/photo-1612874742237-6526221588e3?w=400").isVeg(false).isAvailable(true).rating(4.7).ratingCount(156).prepTimeMinutes(20).build(),
                    MenuItem.builder().category(cat2).name("Fettuccine Alfredo").description("Creamy parmesan sauce with fettuccine").price(14.99).imageUrl("https://images.unsplash.com/photo-1645112411341-6c4fd023714a?w=400").isVeg(true).isAvailable(true).rating(4.6).ratingCount(134).prepTimeMinutes(18).build(),
                    MenuItem.builder().category(cat2).name("Penne Arrabbiata").description("Spicy tomato sauce with garlic and chili").price(13.99).imageUrl("https://images.unsplash.com/photo-1563379926898-05f4575a45d8?w=400").isVeg(true).isAvailable(true).rating(4.4).ratingCount(98).prepTimeMinutes(15).build(),
                    MenuItem.builder().category(cat3).name("Margherita Pizza").description("San Marzano tomatoes, mozzarella, fresh basil").price(14.99).imageUrl("https://images.unsplash.com/photo-1574071318508-1cdbab80d002?w=400").isVeg(true).isAvailable(true).rating(4.8).ratingCount(245).prepTimeMinutes(15).build(),
                    MenuItem.builder().category(cat3).name("Pepperoni Pizza").description("Classic pepperoni with mozzarella").price(16.99).imageUrl("https://images.unsplash.com/photo-1628840042765-356cda07504e?w=400").isVeg(false).isAvailable(true).rating(4.7).ratingCount(198).prepTimeMinutes(15).build(),
                    MenuItem.builder().category(cat3).name("Quattro Formaggi").description("Four cheese pizza - mozzarella, gorgonzola, parmesan, fontina").price(17.99).imageUrl("https://images.unsplash.com/photo-1571066811602-716837d681de?w=400").isVeg(true).isAvailable(true).rating(4.5).ratingCount(87).prepTimeMinutes(15).build(),
                    MenuItem.builder().category(cat4).name("Tiramisu").description("Classic Italian coffee-flavored dessert").price(8.99).imageUrl("https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?w=400").isVeg(true).isAvailable(true).rating(4.9).ratingCount(167).prepTimeMinutes(5).build(),
                    MenuItem.builder().category(cat4).name("Gelato").description("Assorted Italian ice cream flavors").price(6.99).imageUrl("https://images.unsplash.com/photo-1501443762994-82bd5dace89a?w=400").isVeg(true).isAvailable(true).rating(4.6).ratingCount(123).prepTimeMinutes(3).build()
            ));

            Restaurant r2 = restaurantRepository.save(Restaurant.builder()
                    .owner(owner1)
                    .name("Dragon Palace")
                    .description("Traditional Chinese cuisine with a modern twist. Experience the flavors of Sichuan and Canton.")
                    .cuisineType("Chinese")
                    .address("456 Oak Avenue")
                    .city("New York")
                    .latitude(40.7580)
                    .longitude(-73.9855)
                    .phone("+1-212-555-0102")
                    .email("info@dragonpalace.com")
                    .rating(4.3)
                    .ratingCount(189)
                    .priceRange(PriceRange.MODERATE)
                    .deliveryTimeMinutes(40)
                    .deliveryFee(3.49)
                    .minOrderAmount(20.0)
                    .isActive(true)
                    .imageUrl("https://images.unsplash.com/photo-1526318896980-cf78c088247c?w=800")
                    .openingTime("11:30")
                    .closingTime("23:00")
                    .build());

            Category cat5 = categoryRepository.save(Category.builder()
                    .restaurant(r2)
                    .name("Appetizers")
                    .description("Traditional starters")
                    .displayOrder(1)
                    .isActive(true)
                    .build());

            Category cat6 = categoryRepository.save(Category.builder()
                    .restaurant(r2)
                    .name("Main Course")
                    .description("Signature dishes")
                    .displayOrder(2)
                    .isActive(true)
                    .build());

            Category cat7 = categoryRepository.save(Category.builder()
                    .restaurant(r2)
                    .name("Noodles & Rice")
                    .description("Staple dishes")
                    .displayOrder(3)
                    .isActive(true)
                    .build());

            menuItemRepository.saveAll(Arrays.asList(
                    MenuItem.builder().category(cat5).name("Spring Rolls").description("Crispy vegetable spring rolls (4 pcs)").price(7.99).imageUrl("https://images.unsplash.com/photo-1544025162-d76694265947?w=400").isVeg(true).isAvailable(true).rating(4.2).ratingCount(78).prepTimeMinutes(12).build(),
                    MenuItem.builder().category(cat5).name("Dim Sum Platter").description("Assorted steamed dumplings (6 pcs)").price(12.99).imageUrl("https://images.unsplash.com/photo-1496116218417-1a781b1c416c?w=400").isVeg(false).isAvailable(true).rating(4.6).ratingCount(92).prepTimeMinutes(15).build(),
                    MenuItem.builder().category(cat6).name("Kung Pao Chicken").description("Spicy diced chicken with peanuts").price(15.99).imageUrl("https://images.unsplash.com/photo-1525755662778-989d0524087e?w=400").isVeg(false).isAvailable(true).rating(4.5).ratingCount(134).prepTimeMinutes(18).build(),
                    MenuItem.builder().category(cat6).name("Sweet & Sour Pork").description("Crispy pork in tangy sauce").price(14.99).imageUrl("https://images.unsplash.com/photo-1582169296194-e4d644c48063?w=400").isVeg(false).isAvailable(true).rating(4.4).ratingCount(109).prepTimeMinutes(20).build(),
                    MenuItem.builder().category(cat6).name("Mapo Tofu").description("Spicy tofu in Sichuan sauce").price(12.99).imageUrl("https://images.unsplash.com/photo-1582452919651-bf27f2f7e6d0?w=400").isVeg(true).isAvailable(true).rating(4.3).ratingCount(67).prepTimeMinutes(15).build(),
                    MenuItem.builder().category(cat7).name("Chow Mein").description("Stir-fried noodles with vegetables").price(11.99).imageUrl("https://images.unsplash.com/photo-1585032226651-759b368d7246?w=400").isVeg(true).isAvailable(true).rating(4.4).ratingCount(156).prepTimeMinutes(12).build(),
                    MenuItem.builder().category(cat7).name("Fried Rice").description("Egg fried rice with vegetables").price(10.99).imageUrl("https://images.unsplash.com/photo-1603133872878-684f208fb84b?w=400").isVeg(true).isAvailable(true).rating(4.2).ratingCount(178).prepTimeMinutes(10).build()
            ));

            Restaurant r3 = restaurantRepository.save(Restaurant.builder()
                    .owner(owner2)
                    .name("Taj Palace")
                    .description("Authentic Indian cuisine featuring flavors from North and South India.")
                    .cuisineType("Indian")
                    .address("789 Spice Lane")
                    .city("New York")
                    .latitude(40.7484)
                    .longitude(-73.9857)
                    .phone("+1-212-555-0103")
                    .email("info@tajpalace.com")
                    .rating(4.6)
                    .ratingCount(312)
                    .priceRange(PriceRange.MODERATE)
                    .deliveryTimeMinutes(45)
                    .deliveryFee(2.49)
                    .minOrderAmount(18.0)
                    .isActive(true)
                    .imageUrl("https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=800")
                    .openingTime("12:00")
                    .closingTime("23:00")
                    .build());

            Category cat8 = categoryRepository.save(Category.builder()
                    .restaurant(r3)
                    .name("Starters")
                    .description("Tasty appetizers")
                    .displayOrder(1)
                    .isActive(true)
                    .build());

            Category cat9 = categoryRepository.save(Category.builder()
                    .restaurant(r3)
                    .name("Main Course")
                    .description("Curries and biryanis")
                    .displayOrder(2)
                    .isActive(true)
                    .build());

            Category cat10 = categoryRepository.save(Category.builder()
                    .restaurant(r3)
                    .name("Breads")
                    .description("Fresh Indian breads")
                    .displayOrder(3)
                    .isActive(true)
                    .build());

            menuItemRepository.saveAll(Arrays.asList(
                    MenuItem.builder().category(cat8).name("Samosa").description("Crispy pastry with spiced potatoes (2 pcs)").price(5.99).imageUrl("https://images.unsplash.com/photo-1601050690597-df0568f70950?w=400").isVeg(true).isAvailable(true).rating(4.5).ratingCount(234).prepTimeMinutes(10).build(),
                    MenuItem.builder().category(cat8).name("Paneer Tikka").description("Grilled cottage cheese in spices").price(10.99).imageUrl("https://images.unsplash.com/photo-1567188040759-fb8a883dc6d8?w=400").isVeg(true).isAvailable(true).rating(4.7).ratingCount(167).prepTimeMinutes(15).build(),
                    MenuItem.builder().category(cat8).name("Chicken Tikka").description("Tender grilled chicken pieces").price(11.99).imageUrl("https://images.unsplash.com/photo-1599487488170-d11ec9c172f0?w=400").isVeg(false).isAvailable(true).rating(4.6).ratingCount(145).prepTimeMinutes(15).build(),
                    MenuItem.builder().category(cat9).name("Butter Chicken").description("Creamy tomato curry with tender chicken").price(15.99).imageUrl("https://images.unsplash.com/photo-1603894584373-5ac82b2ae398?w=400").isVeg(false).isAvailable(true).rating(4.8).ratingCount(289).prepTimeMinutes(20).build(),
                    MenuItem.builder().category(cat9).name("Dal Makhani").description("Creamy black lentils slow-cooked overnight").price(12.99).imageUrl("https://images.unsplash.com/photo-1546833998-877b37c2e5c6?w=400").isVeg(true).isAvailable(true).rating(4.6).ratingCount(198).prepTimeMinutes(18).build(),
                    MenuItem.builder().category(cat9).name("Chicken Biryani").description("Aromatic rice with spiced chicken").price(16.99).imageUrl("https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=400").isVeg(false).isAvailable(true).rating(4.9).ratingCount(345).prepTimeMinutes(25).build(),
                    MenuItem.builder().category(cat9).name("Palak Paneer").description("Spinach curry with cottage cheese").price(13.99).imageUrl("https://images.unsplash.com/photo-1601050690597-df0568f70950?w=400").isVeg(true).isAvailable(true).rating(4.5).ratingCount(167).prepTimeMinutes(18).build(),
                    MenuItem.builder().category(cat10).name("Garlic Naan").description("Leavened bread with garlic").price(3.99).imageUrl("https://images.unsplash.com/photo-1565557623262-b51c2513a641?w=400").isVeg(true).isAvailable(true).rating(4.7).ratingCount(278).prepTimeMinutes(8).build(),
                    MenuItem.builder().category(cat10).name("Butter Naan").description("Soft bread brushed with butter").price(2.99).imageUrl("https://images.unsplash.com/photo-1574448857443-dc1d7e9c4dad?w=400").isVeg(true).isAvailable(true).rating(4.5).ratingCount(234).prepTimeMinutes(6).build()
            ));

            Restaurant r4 = restaurantRepository.save(Restaurant.builder()
                    .owner(owner2)
                    .name("Sushi Master")
                    .description("Premium Japanese sushi and sashimi prepared by expert chefs.")
                    .cuisineType("Japanese")
                    .address("321 Cherry Blossom Way")
                    .city("New York")
                    .latitude(40.7614)
                    .longitude(-73.9776)
                    .phone("+1-212-555-0104")
                    .email("info@sushimaster.com")
                    .rating(4.8)
                    .ratingCount(267)
                    .priceRange(PriceRange.EXPENSIVE)
                    .deliveryTimeMinutes(30)
                    .deliveryFee(4.99)
                    .minOrderAmount(30.0)
                    .isActive(true)
                    .imageUrl("https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=800")
                    .openingTime("12:00")
                    .closingTime("22:30")
                    .build());

            Category cat11 = categoryRepository.save(Category.builder()
                    .restaurant(r4)
                    .name("Sashimi")
                    .description("Fresh raw fish")
                    .displayOrder(1)
                    .isActive(true)
                    .build());

            Category cat12 = categoryRepository.save(Category.builder()
                    .restaurant(r4)
                    .name("Rolls")
                    .description("Specialty rolls")
                    .displayOrder(2)
                    .isActive(true)
                    .build());

            Category cat13 = categoryRepository.save(Category.builder()
                    .restaurant(r4)
                    .name("Nigiri")
                    .description("Hand-pressed sushi")
                    .displayOrder(3)
                    .isActive(true)
                    .build());

            menuItemRepository.saveAll(Arrays.asList(
                    MenuItem.builder().category(cat11).name("Salmon Sashimi").description("Fresh Atlantic salmon (8 pcs)").price(18.99).imageUrl("https://images.unsplash.com/photo-1579584425555-c3ce17fd4351?w=400").isVeg(false).isAvailable(true).rating(4.9).ratingCount(189).prepTimeMinutes(10).build(),
                    MenuItem.builder().category(cat11).name("Tuna Sashimi").description("Premium bluefin tuna (8 pcs)").price(22.99).imageUrl("https://images.unsplash.com/photo-1617196034183-421b4040ed20?w=400").isVeg(false).isAvailable(true).rating(4.9).ratingCount(145).prepTimeMinutes(10).build(),
                    MenuItem.builder().category(cat12).name("Dragon Roll").description("Shrimp tempura, avocado, eel, unagi sauce").price(16.99).imageUrl("https://images.unsplash.com/photo-1579584425555-c3ce17fd4351?w=400").isVeg(false).isAvailable(true).rating(4.8).ratingCount(234).prepTimeMinutes(12).build(),
                    MenuItem.builder().category(cat12).name("Rainbow Roll").description("California roll topped with assorted fish").price(17.99).imageUrl("https://images.unsplash.com/photo-1613823593364-830b77a3ec42?w=400").isVeg(false).isAvailable(true).rating(4.7).ratingCount(198).prepTimeMinutes(12).build(),
                    MenuItem.builder().category(cat12).name("Vegetable Roll").description("Cucumber, avocado, asparagus, carrot").price(10.99).imageUrl("https://images.unsplash.com/photo-1617196034796-73dfa7b1fd56?w=400").isVeg(true).isAvailable(true).rating(4.5).ratingCount(87).prepTimeMinutes(10).build(),
                    MenuItem.builder().category(cat13).name("Salmon Nigiri").description("Salmon over pressed rice (2 pcs)").price(7.99).imageUrl("https://images.unsplash.com/photo-1611143669185-af224c5e3252?w=400").isVeg(false).isAvailable(true).rating(4.8).ratingCount(156).prepTimeMinutes(8).build(),
                    MenuItem.builder().category(cat13).name("Ebi Nigiri").description("Cooked shrimp over pressed rice (2 pcs)").price(6.99).imageUrl("https://images.unsplash.com/photo-1553621042-f6e147245754?w=400").isVeg(false).isAvailable(true).rating(4.6).ratingCount(123).prepTimeMinutes(8).build()
            ));

            Restaurant r5 = restaurantRepository.save(Restaurant.builder()
                    .owner(owner1)
                    .name("Burger Barn")
                    .description("Gourmet burgers made with 100% Angus beef and fresh ingredients.")
                    .cuisineType("American")
                    .address("555 Grill Street")
                    .city("New York")
                    .latitude(40.7282)
                    .longitude(-73.7949)
                    .phone("+1-212-555-0105")
                    .email("info@burgerbarn.com")
                    .rating(4.4)
                    .ratingCount(445)
                    .priceRange(PriceRange.BUDGET)
                    .deliveryTimeMinutes(25)
                    .deliveryFee(1.99)
                    .minOrderAmount(10.0)
                    .isActive(true)
                    .imageUrl("https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=800")
                    .openingTime("10:00")
                    .closingTime("23:00")
                    .build());

            Category cat14 = categoryRepository.save(Category.builder()
                    .restaurant(r5)
                    .name("Burgers")
                    .description("Signature burgers")
                    .displayOrder(1)
                    .isActive(true)
                    .build());

            Category cat15 = categoryRepository.save(Category.builder()
                    .restaurant(r5)
                    .name("Sides")
                    .description("Perfect companions")
                    .displayOrder(2)
                    .isActive(true)
                    .build());

            menuItemRepository.saveAll(Arrays.asList(
                    MenuItem.builder().category(cat14).name("Classic Cheeseburger").description("Beef patty, cheddar, lettuce, tomato, onion").price(9.99).imageUrl("https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=400").isVeg(false).isAvailable(true).rating(4.5).ratingCount(456).prepTimeMinutes(12).build(),
                    MenuItem.builder().category(cat14).name("Bacon BBQ Burger").description("Beef, bacon, BBQ sauce, onion rings").price(12.99).imageUrl("https://images.unsplash.com/photo-1553979459-d2229ba7433b?w=400").isVeg(false).isAvailable(true).rating(4.7).ratingCount(367).prepTimeMinutes(15).build(),
                    MenuItem.builder().category(cat14).name("Veggie Burger").description("Plant-based patty with fresh vegetables").price(10.99).imageUrl("https://images.unsplash.com/photo-1520072959219-c595dc870360?w=400").isVeg(true).isAvailable(true).rating(4.3).ratingCount(189).prepTimeMinutes(12).build(),
                    MenuItem.builder().category(cat15).name("French Fries").description("Crispy golden fries").price(3.99).imageUrl("https://images.unsplash.com/photo-1573080496219-bb080dd4f877?w=400").isVeg(true).isAvailable(true).rating(4.4).ratingCount(567).prepTimeMinutes(6).build(),
                    MenuItem.builder().category(cat15).name("Onion Rings").description("Crispy battered onion rings").price(4.99).imageUrl("https://images.unsplash.com/photo-1639024471283-03518883512d?w=400").isVeg(true).isAvailable(true).rating(4.6).ratingCount(234).prepTimeMinutes(8).build(),
                    MenuItem.builder().category(cat15).name("Milkshake").description("Creamy vanilla, chocolate, or strawberry").price(5.99).imageUrl("https://images.unsplash.com/photo-1572490122747-3968b75cc699?w=400").isVeg(true).isAvailable(true).rating(4.7).ratingCount(345).prepTimeMinutes(5).build()
            ));

            promoCodeRepository.save(PromoCode.builder()
                    .code("WELCOME20")
                    .description("20% off on your first order")
                    .discountType(DiscountType.PERCENTAGE)
                    .discountValue(20.0)
                    .minOrderAmount(25.0)
                    .maxDiscount(15.0)
                    .usageLimit(1000)
                    .usedCount(0)
                    .isActive(true)
                    .build());

            promoCodeRepository.save(PromoCode.builder()
                    .code("FLAT50")
                    .description("Flat $50 off on orders above $100")
                    .discountType(DiscountType.FIXED)
                    .discountValue(50.0)
                    .minOrderAmount(100.0)
                    .usageLimit(500)
                    .usedCount(0)
                    .isActive(true)
                    .build());

            promoCodeRepository.save(PromoCode.builder()
                    .code("FREEDELIVERY")
                    .description("Free delivery on any order")
                    .discountType(DiscountType.FIXED)
                    .discountValue(5.0)
                    .minOrderAmount(30.0)
                    .usageLimit(null)
                    .usedCount(0)
                    .isActive(true)
                    .build());

            System.out.println("Sample data initialized successfully!");
        };
    }
}
