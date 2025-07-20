-- User
INSERT INTO users (id, email, name, password) VALUES (UUID_TO_BIN('e2c23cc6-b52c-484a-9ab7-a877dc92fb37'), 'hello@yumatic.app', 'Yumatic', '$2a$12$kqwANjHJItvVIEdyKYy7e.DmwyHk3xYx2mLihZVtQ/qunNIci28by');

-- Vegetables
INSERT INTO ingredients (name, category) VALUES ('Carrots', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Potatoes', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Onions', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Tomatoes', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Garlic', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Bell Peppers', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Lettuce', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Cucumbers', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Spinach', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Broccoli', 'VEGETABLES');

-- Fruits
INSERT INTO ingredients (name, category) VALUES ('Apples', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Bananas', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Oranges', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Grapes', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Strawberries', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Lemons', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Blueberries', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Watermelon', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Pineapple', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Avocado', 'FRUITS');

-- Grains
INSERT INTO ingredients (name, category) VALUES ('Rice', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Wheat Flour', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Oats', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Corn', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Quinoa', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Barley', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Bulgar', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Pasta', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Millet', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Couscous', 'GRAINS');

-- Legumes
INSERT INTO ingredients (name, category) VALUES ('Black Beans', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Chickpeas', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Lentils', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Kidney Beans', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Pinto Beans', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Green Peas', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Soybeans ', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Navy Beans', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Split Peas', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Black-Eyed Peas', 'LEGUMES');

-- Meats
INSERT INTO ingredients (name, category) VALUES ('Chicken Breast', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Chicken Wings', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Ground Beef', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Pork Chops', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Bacon', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Sausage', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Turkey', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Steak', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Ham', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Lamb', 'MEATS');

-- Seafood
INSERT INTO ingredients (name, category) VALUES ('Salmon', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Shrimps', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Tuna', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Cod', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Tilapia', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Crab', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Lobster', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Scallops', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Clams', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Mussels', 'SEAFOOD');

-- Dairy
INSERT INTO ingredients (name, category) VALUES ('Milk', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Cheese', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Yogurt', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Butter', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Sour Cream', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Cream Cheese', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Ice Cream', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Cottage Cheese', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Buttermilk', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Heavy Cream', 'DAIRY');

-- Fats & Oils
INSERT INTO ingredients (name, category) VALUES ('Olive Oil', 'FATS_AND_OILS');
INSERT INTO ingredients (name, category) VALUES ('Vegetable Oil', 'FATS_AND_OILS');
INSERT INTO ingredients (name, category) VALUES ('Canola Oil', 'FATS_AND_OILS');
INSERT INTO ingredients (name, category) VALUES ('Coconut Oil', 'FATS_AND_OILS');
INSERT INTO ingredients (name, category) VALUES ('Avocado Oil', 'FATS_AND_OILS');
INSERT INTO ingredients (name, category) VALUES ('Sesame Oil', 'FATS_AND_OILS');
INSERT INTO ingredients (name, category) VALUES ('Peanut Oil', 'FATS_AND_OILS');
INSERT INTO ingredients (name, category) VALUES ('Lard', 'FATS_AND_OILS');
INSERT INTO ingredients (name, category) VALUES ('Ghee', 'FATS_AND_OILS');

-- Herbs & Spices
INSERT INTO ingredients (name, category) VALUES ('Basil', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Parsley', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Cilantro', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Thyme', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Rosemary', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Oregano', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Dill', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Sage', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Cinnamon', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Cumin', 'HERBS_AND_SPICES');

-- Sweeteners
INSERT INTO ingredients (name, category) VALUES ('White Sugar', 'SWEETENERS');
INSERT INTO ingredients (name, category) VALUES ('Brown Sugar', 'SWEETENERS');
INSERT INTO ingredients (name, category) VALUES ('Powdered Sugar', 'SWEETENERS');
INSERT INTO ingredients (name, category) VALUES ('Honey', 'SWEETENERS');
INSERT INTO ingredients (name, category) VALUES ('Maple Syrup', 'SWEETENERS');
INSERT INTO ingredients (name, category) VALUES ('Agave Nectar', 'SWEETENERS');
INSERT INTO ingredients (name, category) VALUES ('Corn Syrup', 'SWEETENERS');
INSERT INTO ingredients (name, category) VALUES ('Stevia', 'SWEETENERS');
INSERT INTO ingredients (name, category) VALUES ('Coconut Sugar', 'SWEETENERS');
INSERT INTO ingredients (name, category) VALUES ('Molasses', 'SWEETENERS');

-- Condiments & Sauces
INSERT INTO ingredients (name, category) VALUES ('Ketchup', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Mustard', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Mayonnaise', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Soy Sauce', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Hot Sauce', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Barbecue Sauce', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Vinegar', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Chili Sauce', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Ranch Dressing', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Caesar Sauce', 'CONDIMENTS_AND_SAUCES');

-- Nuts & Seeds
INSERT INTO ingredients (name, category) VALUES ('Almonds', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Walnuts', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Cashews', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Pecans', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Hazelnuts', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Peanuts', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Pumpkin Seeds', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Sunflower Seeds', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Chia Seeds', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Flaxseeds', 'NUTS_AND_SEEDS');

-- Plant Based
INSERT INTO ingredients (name, category) VALUES ('Tofu', 'PLANT_BASED');
INSERT INTO ingredients (name, category) VALUES ('Tempeh', 'PLANT_BASED');
INSERT INTO ingredients (name, category) VALUES ('Seitan', 'PLANT_BASED');
INSERT INTO ingredients (name, category) VALUES ('Edamame', 'PLANT_BASED');
INSERT INTO ingredients (name, category) VALUES ('Nutritional Yeast', 'PLANT_BASED');