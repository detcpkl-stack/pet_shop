package com.pawfect.petshop.java.data;

import com.pawfect.petshop.java.model.Product;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PetShopRepository {
    public static final List<String> CATEGORIES = Arrays.asList(
            "All", "Dogs", "Cats", "Birds", "Fish", "Small Pets"
    );

    public static List<Product> createInitialProducts() {
        List<Product> list = new ArrayList<>();
        list.add(new Product("1", "DOG-FD-001", "Wild Salmon & Sweet Potato Kibble", "Blue Ridge Pets", "Dogs", 54.99, "12 kg", 4.9, 24, 8, "Grain-free high-protein formula enriched with omega-3 fatty acids for healthy skin and shiny coat.", "🥩"));
        list.add(new Product("2", "DOG-TY-002", "Indestructible Rope & Rubber Tug", "BarkStrong", "Dogs", 16.50, "Large", 4.7, 42, 10, "Heavy-duty woven cotton rope fused with natural non-toxic rubber for aggressive chewers.", "🪢"));
        list.add(new Product("3", "DOG-BD-003", "Orthopedic Memory Foam Lounger", "SnoozePaws", "Dogs", 79.00, "90 x 70 cm", 4.8, 5, 6, "Bolstered orthopedic dog bed with machine-washable water-resistant microsuede cover.", "🛏️"));
        list.add(new Product("4", "DOG-TR-004", "Freeze-Dried Beef Liver Bites", "PureBites", "Dogs", 14.25, "250 g", 4.9, 38, 12, "Single-ingredient training treats gently freeze-dried to lock in aroma and nutrients.", "🦴"));
        list.add(new Product("5", "CAT-FD-005", "Indoor Hairball Control Chicken Pate", "WhiskerChef", "Cats", 32.00, "24 x 85 g", 4.6, 19, 10, "Balanced wet food multipack formulated with natural fiber to support indoor digestive health.", "🍗"));
        list.add(new Product("6", "CAT-LT-006", "Activated Charcoal Clumping Litter", "FreshStep Pro", "Cats", 24.99, "10 kg", 4.8, 4, 8, "99.9% dust-free bentonite clay litter with rapid odor-trapping activated carbon.", "🪣"));
        list.add(new Product("7", "CAT-TW-007", "Multi-Tier Sisal Scratching Condo", "FelineHaven", "Cats", 115.00, "145 cm", 4.9, 7, 4, "Sturdy multi-level cat tree featuring natural sisal posts, plush hammock, and perch.", "🏰"));
        list.add(new Product("8", "CAT-TY-008", "Interactive Laser & Feather Wand", "PurrPlay", "Cats", 19.99, "Standard", 4.5, 0, 8, "Automatic rotating teaser wand with replaceable natural feathers and safe LED pointer.", "🪶"));
        list.add(new Product("9", "BRD-FD-009", "Tropical Parrot Nut & Fruit Medley", "AvianGold", "Birds", 22.50, "2.5 kg", 4.8, 16, 6, "Fortified seed, papaya, almond, and pellet blend tailored for medium to large parrots.", "🌰"));
        list.add(new Product("10", "BRD-CG-010", "Natural Java Wood Swing & Perch", "WingRest", "Birds", 18.00, "Medium", 4.7, 11, 5, "Ergonomic multi-branch hardwood perch promoting natural foot exercise and beak trimming.", "🪵"));
        list.add(new Product("11", "FSH-AQ-011", "Rimless Ultra-Clear Nano Aquarium Kit", "AquaVista", "Fish", 89.99, "30 Liters", 4.8, 3, 4, "Low-iron beveled glass tank with silent waterfall filter and full-spectrum plant LED.", "🪸"));
        list.add(new Product("12", "FSH-FD-012", "Color-Enhancing Tropical Flakes", "TetraGlow", "Fish", 11.50, "200 g", 4.6, 50, 15, "Clean-water formula packed with spirulina and astaxanthin for vibrant tropical fish.", "🥫"));
        list.add(new Product("13", "SML-FD-013", "1st Cut Organic Timothy Hay Bale", "MeadowHarvest", "Small Pets", 26.00, "4.5 kg", 4.9, 14, 6, "Sun-cured high-fiber timothy hay essential for rabbit and guinea pig dental health.", "🌾"));
        list.add(new Product("14", "SML-HB-014", "Cedar Hideout & Chew Castle", "BurrowCraft", "Small Pets", 29.50, "35 x 25 cm", 4.7, 9, 4, "Kiln-dried pet-safe wooden hideaway with dual entrances and rooftop sun deck.", "🏠"));
        list.add(new Product("15", "DOG-GR-015", "Oatmeal & Aloe Soothing Shampoo", "GentleCoat", "Dogs", 15.75, "500 ml", 4.8, 28, 10, "Soap-free hypoallergenic formula designed to calm dry, itchy skin and leave a fresh scent.", "🧴"));
        return list;
    }
}
