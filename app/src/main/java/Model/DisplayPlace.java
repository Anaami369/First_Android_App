package Model;

import java.util.List;

public class DisplayPlace {
    private String name;
    private String address;
    private List<String> types;
    private String type;// Change from String to List<String>
    private double rating;
    private String photoReference;
    private double latitude;    // new
    private double longitude;   // new
    private double distanceKm;

    public DisplayPlace(String name, String address, List<String> types, double rating, String photoReference) {
        this.name = name;
        this.address = address;
        this.types = types;
        this.type = type;
        this.rating = rating;
        this.photoReference = photoReference;
    }

    public DisplayPlace(String name, String address, List<String> types, double rating, String photoReference,
                        double latitude, double longitude) {
        this.name = name;
        this.address = address;
        this.types = types;
        this.rating = rating;
        this.photoReference = photoReference;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public DisplayPlace(String name, String address, List<String> types, double rating, String photoReference,
                        double latitude, double longitude, double distanceKm) {
        this.name = name;
        this.address = address;
        this.types = types;
        this.rating = rating;
        this.photoReference = photoReference;
        this.latitude = latitude;
        this.longitude = longitude;
        this.distanceKm = distanceKm;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public List<String> getTypes() {
        return types;
    }

    public String getType() {
        return type;
    }

    public double getRating() {
        return rating;
    }

    public String getPhotoReference() {
        return photoReference;
    }

    // Getters for latitude and longitude
    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    // Returns types as a comma separated, human-readable string (e.g. "Museum, Cafe, Bar")
    public String getTypesAsString() {
        if (types == null || types.isEmpty()) return "Unknown";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < types.size(); i++) {
            String pretty = prettifyType(types.get(i));
            sb.append(pretty);
            if (i < types.size() - 1) sb.append(", ");
        }
        return sb.toString();
    }

    // Convert API type strings to human-readable names
    private String prettifyType(String type) {
        switch (type.toLowerCase()) {
            case "accounting":
                return "Accounting";
            case "airport":
                return "Airport";
            case "amusement_park":
                return "Amusement Park";
            case "aquarium":
                return "Aquarium";
            case "art_gallery":
                return "Art Gallery";
            case "atm":
                return "ATM";
            case "bakery":
                return "Bakery";
            case "bank":
                return "Bank";
            case "bar":
                return "Bar";
            case "beauty_salon":
                return "Beauty Salon";
            case "bicycle_store":
                return "Bicycle Store";
            case "book_store":
                return "Book Store";
            case "bowling_alley":
                return "Bowling Alley";
            case "bus_station":
                return "Bus Station";
            case "cafe":
                return "Cafe";
            case "campground":
                return "Campground";
            case "car_dealer":
                return "Car Dealer";
            case "car_rental":
                return "Car Rental";
            case "car_repair":
                return "Car Repair";
            case "car_wash":
                return "Car Wash";
            case "casino":
                return "Casino";
            case "cemetery":
                return "Cemetery";
            case "church":
                return "Church";
            case "city_hall":
                return "City Hall";
            case "clothing_store":
                return "Clothing Store";
            case "convenience_store":
                return "Convenience Store";
            case "courthouse":
                return "Courthouse";
            case "dentist":
                return "Dentist";
            case "department_store":
                return "Department Store";
            case "doctor":
                return "Doctor";
            case "drugstore":
                return "Drugstore";
            case "electrician":
                return "Electrician";
            case "electronics_store":
                return "Electronics Store";
            case "embassy":
                return "Embassy";
            case "fire_station":
                return "Fire Station";
            case "florist":
                return "Florist";
            case "funeral_home":
                return "Funeral Home";
            case "furniture_store":
                return "Furniture Store";
            case "gas_station":
                return "Gas Station";
            case "gym":
                return "Gym";
            case "hair_care":
                return "Hair Care";
            case "hardware_store":
                return "Hardware Store";
            case "hindu_temple":
                return "Hindu Temple";
            case "home_goods_store":
                return "Home Goods Store";
            case "hospital":
                return "Hospital";
            case "insurance_agency":
                return "Insurance Agency";
            case "jewelry_store":
                return "Jewelry Store";
            case "laundry":
                return "Laundry";
            case "lawyer":
                return "Lawyer";
            case "library":
                return "Library";
            case "light_rail_station":
                return "Light Rail Station";
            case "liquor_store":
                return "Liquor Store";
            case "local_government_office":
                return "Local Government Office";
            case "locksmith":
                return "Locksmith";
            case "lodging":
                return "Lodging";
            case "meal_delivery":
                return "Meal Delivery";
            case "meal_takeaway":
                return "Meal Takeaway";
            case "movie_rental":
                return "Movie Rental";
            case "movie_theater":
                return "Movie Theater";
            case "moving_company":
                return "Moving Company";
            case "museum":
                return "Museum";
            case "night_club":
                return "Night Club";
            case "painter":
                return "Painter";
            case "park":
                return "Park";
            case "parking":
                return "Parking";
            case "pet_store":
                return "Pet Store";
            case "pharmacy":
                return "Pharmacy";
            case "physiotherapist":
                return "Physiotherapist";
            case "plumber":
                return "Plumber";
            case "police":
                return "Police";
            case "post_office":
                return "Post Office";
            case "primary_school":
                return "Primary School";
            case "real_estate_agency":
                return "Real Estate Agency";
            case "restaurant":
                return "Restaurant";
            case "roofing_contractor":
                return "Roofing Contractor";
            case "rv_park":
                return "RV Park";
            case "school":
                return "School";
            case "secondary_school":
                return "Secondary School";
            case "shoe_store":
                return "Shoe Store";
            case "shopping_mall":
                return "Shopping Mall";
            case "spa":
                return "Spa";
            case "stadium":
                return "Stadium";
            case "storage":
                return "Storage";
            case "store":
                return "Store";
            case "subway_station":
                return "Subway Station";
            case "supermarket":
                return "Supermarket";
            case "synagogue":
                return "Synagogue";
            case "taxi_stand":
                return "Taxi Stand";
            case "tourist_attraction":
                return "Tourist Attraction";
            case "train_station":
                return "Train Station";
            case "transit_station":
                return "Transit Station";
            case "travel_agency":
                return "Travel Agency";
            case "university":
                return "University";
            case "veterinary_care":
                return "Veterinary Care";
            case "zoo":
                return "Zoo";

            // Add more cases as needed
            default:
                // Capitalize first letter by default
                return type.substring(0, 1).toUpperCase() + type.substring(1);
        }
    }
}
