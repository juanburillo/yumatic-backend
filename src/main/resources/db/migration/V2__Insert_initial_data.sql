-- User
INSERT INTO users (id, email, name, password) VALUES (UUID_TO_BIN('e2c23cc6-b52c-484a-9ab7-a877dc92fb37'), 'hello@yumatic.app', 'Yumatic', '$2a$12$kqwANjHJItvVIEdyKYy7e.DmwyHk3xYx2mLihZVtQ/qunNIci28by');

-- Meats
INSERT INTO ingredients (name, category) VALUES ('Chicken Breast', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Ground Beef', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Chicken Thigh', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Bacon', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Pork Loin', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Ham', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Beef Steak', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Sausage', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Ground Pork', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Turkey Breast', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Chorizo', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Pork Belly', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Lamb Chop', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Veal', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Duck Breast', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Rabbit', 'MEATS');
INSERT INTO ingredients (name, category) VALUES ('Lamb Shoulder', 'MEATS');

-- Vegetables
INSERT INTO ingredients (name, category) VALUES ('Onion', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Garlic', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Tomato', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Potato', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Carrot', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Bell Pepper', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Spinach', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Lettuce', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Zucchini', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Broccoli', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Celery', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Cucumber', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Cabbage', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Sweet Potato', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Mushroom', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Cauliflower', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Corn', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Eggplant', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Leek', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Asparagus', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Pumpkin', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Brussels Sprout', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Kale', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Butternut Squash', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Shallot', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Green Pepper', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Beetroot', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Arugula', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Fennel', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Artichoke', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Turnip', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Parsnip', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Radish', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Chard', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Endive', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Watercress', 'VEGETABLES');
INSERT INTO ingredients (name, category) VALUES ('Okra', 'VEGETABLES');

-- Grains
INSERT INTO ingredients (name, category) VALUES ('White Rice', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Spaghetti', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('All-Purpose Flour', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Oats', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Penne', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Breadcrumbs', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Macaroni', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Noodles', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Basmati Rice', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Brown Rice', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Couscous', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Whole Wheat Flour', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Quinoa', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Lasagne Sheets', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Orzo', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Jasmine Rice', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Bulgur', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Barley', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Corn Flour', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Semolina', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Buckwheat', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Rye', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Bomba Rice', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Rice Flour', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Chickpea Flour', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Farro', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Millet', 'GRAINS');
INSERT INTO ingredients (name, category) VALUES ('Spelt', 'GRAINS');

-- Dairy
INSERT INTO ingredients (name, category) VALUES ('Milk', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Butter', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Heavy Cream', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Yogurt', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Mozzarella', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Parmesan', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Cheddar', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Cream Cheese', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Sour Cream', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Greek Yogurt', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Ricotta', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Feta', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Goat Cheese', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Brie', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Gouda', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Gruyère', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Whipping Cream', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Condensed Milk', 'DAIRY');
INSERT INTO ingredients (name, category) VALUES ('Evaporated Milk', 'DAIRY');

-- Eggs
INSERT INTO ingredients (name, category) VALUES ('Egg', 'EGGS');
INSERT INTO ingredients (name, category) VALUES ('Egg White', 'EGGS');
INSERT INTO ingredients (name, category) VALUES ('Egg Yolk', 'EGGS');
INSERT INTO ingredients (name, category) VALUES ('Quail Egg', 'EGGS');
INSERT INTO ingredients (name, category) VALUES ('Duck Egg', 'EGGS');

-- Seafood
INSERT INTO ingredients (name, category) VALUES ('Salmon', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Tuna', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Shrimp', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Cod', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Sardines', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Tilapia', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Trout', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Hake', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Sea Bass', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Mussels', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Squid', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Clams', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Anchovies', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Mackerel', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Octopus', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Scallops', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Halibut', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Crab', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Oysters', 'SEAFOOD');
INSERT INTO ingredients (name, category) VALUES ('Lobster', 'SEAFOOD');

-- Fruits
INSERT INTO ingredients (name, category) VALUES ('Banana', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Apple', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Lemon', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Orange', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Grape', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Strawberry', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Pear', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Lime', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Avocado', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Mango', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Pineapple', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Watermelon', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Peach', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Kiwi', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Mandarin', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Blueberry', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Melon', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Cherry', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Plum', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Raspberry', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Grapefruit', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Nectarine', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Blackberry', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Apricot', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Clementine', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Coconut', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Pomegranate', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Fig', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Date', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Papaya', 'FRUITS');
INSERT INTO ingredients (name, category) VALUES ('Passion Fruit', 'FRUITS');

-- Legumes
INSERT INTO ingredients (name, category) VALUES ('Chickpeas', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Red Lentils', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Green Lentils', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Black Beans', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Kidney Beans', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Green Peas', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('White Beans', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Pinto Beans', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Brown Lentils', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Cannellini Beans', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Edamame', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Fava Beans', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Split Peas', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Navy Beans', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Lima Beans', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Black-Eyed Peas', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Mung Beans', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Black Lentils', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Adzuki Beans', 'LEGUMES');
INSERT INTO ingredients (name, category) VALUES ('Soybeans', 'LEGUMES');

-- Herbs & Spices
INSERT INTO ingredients (name, category) VALUES ('Salt', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Black Pepper', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Oregano', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Cumin', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Paprika', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Garlic Powder', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Cinnamon', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Thyme', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Rosemary', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Basil', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Bay Leaf', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Parsley', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Chili Flakes', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Turmeric', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Ginger', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Smoked Paprika', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Curry Powder', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Cayenne Pepper', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Coriander', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Onion Powder', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Chili Powder', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Nutmeg', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Dill', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Mint', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Sage', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Tarragon', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Marjoram', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Cardamom', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Clove', 'HERBS_AND_SPICES');
INSERT INTO ingredients (name, category) VALUES ('Saffron', 'HERBS_AND_SPICES');

-- Fats & Oils
INSERT INTO ingredients (name, category) VALUES ('Olive Oil', 'FATS_AND_OILS');
INSERT INTO ingredients (name, category) VALUES ('Vegetable Oil', 'FATS_AND_OILS');
INSERT INTO ingredients (name, category) VALUES ('Sunflower Oil', 'FATS_AND_OILS');
INSERT INTO ingredients (name, category) VALUES ('Coconut Oil', 'FATS_AND_OILS');
INSERT INTO ingredients (name, category) VALUES ('Sesame Oil', 'FATS_AND_OILS');
INSERT INTO ingredients (name, category) VALUES ('Lard', 'FATS_AND_OILS');
INSERT INTO ingredients (name, category) VALUES ('Avocado Oil', 'FATS_AND_OILS');
INSERT INTO ingredients (name, category) VALUES ('Margarine', 'FATS_AND_OILS');

-- Condiments & Sauces
INSERT INTO ingredients (name, category) VALUES ('Mayonnaise', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Ketchup', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Mustard', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Soy Sauce', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Hot Sauce', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Tomato Sauce', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Vinegar', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Worcestershire Sauce', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Balsamic Vinegar', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Apple Cider Vinegar', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Sriracha', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Dijon Mustard', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Pesto', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Tahini', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Fish Sauce', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Oyster Sauce', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Hoisin Sauce', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Teriyaki Sauce', 'CONDIMENTS_AND_SAUCES');
INSERT INTO ingredients (name, category) VALUES ('Barbecue Sauce', 'CONDIMENTS_AND_SAUCES');

-- Nuts & Seeds
INSERT INTO ingredients (name, category) VALUES ('Almond', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Walnut', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Peanut', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Cashew', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Sunflower Seed', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Sesame Seed', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Pumpkin Seed', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Hazelnut', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Pecan', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Pine Nut', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Pistachio', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Chia Seed', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Flaxseed', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Poppy Seed', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Brazil Nut', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Macadamia Nut', 'NUTS_AND_SEEDS');
INSERT INTO ingredients (name, category) VALUES ('Hemp Seed', 'NUTS_AND_SEEDS');

-- Sweeteners
INSERT INTO ingredients (name, category) VALUES ('White Sugar', 'SWEETENERS');
INSERT INTO ingredients (name, category) VALUES ('Brown Sugar', 'SWEETENERS');
INSERT INTO ingredients (name, category) VALUES ('Honey', 'SWEETENERS');
INSERT INTO ingredients (name, category) VALUES ('Maple Syrup', 'SWEETENERS');
INSERT INTO ingredients (name, category) VALUES ('Powdered Sugar', 'SWEETENERS');
INSERT INTO ingredients (name, category) VALUES ('Agave Syrup', 'SWEETENERS');
INSERT INTO ingredients (name, category) VALUES ('Molasses', 'SWEETENERS');
INSERT INTO ingredients (name, category) VALUES ('Stevia', 'SWEETENERS');

-- Plant Based
INSERT INTO ingredients (name, category) VALUES ('Tofu', 'PLANT_BASED');
INSERT INTO ingredients (name, category) VALUES ('Oat Milk', 'PLANT_BASED');
INSERT INTO ingredients (name, category) VALUES ('Coconut Milk', 'PLANT_BASED');
INSERT INTO ingredients (name, category) VALUES ('Almond Milk', 'PLANT_BASED');
INSERT INTO ingredients (name, category) VALUES ('Soy Milk', 'PLANT_BASED');
INSERT INTO ingredients (name, category) VALUES ('Tempeh', 'PLANT_BASED');
INSERT INTO ingredients (name, category) VALUES ('Seitan', 'PLANT_BASED');
INSERT INTO ingredients (name, category) VALUES ('Nutritional Yeast', 'PLANT_BASED');