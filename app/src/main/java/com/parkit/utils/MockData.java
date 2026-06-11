package com.parkit.utils;

import com.parkit.models.ParkingSpot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MockData {

    public static List<ParkingSpot> getParkingSpots() {
        List<ParkingSpot> spots = new ArrayList<>();

        // Spot 1
        ParkingSpot spot1 = new ParkingSpot();
        spot1.setId("spot_001");
        spot1.setTitle("Parking Centro Ñuñoa");
        spot1.setAddress("Av. Ñuñoa 1200, Ñuñoa");
        spot1.setCommune("Ñuñoa");
        spot1.setLatitude(-33.4169);
        spot1.setLongitude(-70.5816);
        spot1.setPricePerMinute(500);
        spot1.setRating(4.8);
        spot1.setReviews(245);
        spot1.setImages(Arrays.asList(
            "https://images.unsplash.com/photo-1506521295926-19cd7c91ae56?w=500",
            "https://images.unsplash.com/photo-1486299267070-83823f5448dd?w=500"
        ));
        spot1.setAmenities(Arrays.asList("WiFi", "Cámara 24/7", "Iluminación LED", "Seguridad"));
        spot1.setDescription("Estacionamiento moderno en el corazón de Ñuñoa. Perfecto para compras y negocios.");
        spot1.setAvailability(true);

        // Spot 2
        ParkingSpot spot2 = new ParkingSpot();
        spot2.setId("spot_002");
        spot2.setTitle("Parking Providencia Mall");
        spot2.setAddress("Av. Providencia 2100, Providencia");
        spot2.setCommune("Providencia");
        spot2.setLatitude(-33.4285);
        spot2.setLongitude(-70.5895);
        spot2.setPricePerMinute(750);
        spot2.setRating(4.6);
        spot2.setReviews(189);
        spot2.setImages(Arrays.asList(
            "https://images.unsplash.com/photo-1469022563149-aa64dbd37dae?w=500"
        ));
        spot2.setAmenities(Arrays.asList("Vigilancia", "Carga eléctrica", "Ascensor"));
        spot2.setDescription("Centro comercial de primer nivel con seguridad incluida.");
        spot2.setAvailability(true);

        // Spot 3
        ParkingSpot spot3 = new ParkingSpot();
        spot3.setId("spot_003");
        spot3.setTitle("Parking Las Condes Centro");
        spot3.setAddress("Av. El Golf 77, Las Condes");
        spot3.setCommune("Las Condes");
        spot3.setLatitude(-33.3918);
        spot3.setLongitude(-70.5647);
        spot3.setPricePerMinute(600);
        spot3.setRating(4.9);
        spot3.setReviews(312);
        spot3.setImages(Arrays.asList(
            "https://images.unsplash.com/photo-1549399542-7e3f8b83ad38?w=500"
        ));
        spot3.setAmenities(Arrays.asList("WiFi", "Cámara 4K", "Valet Parking", "Premium"));
        spot3.setDescription("Estacionamiento premium con servicio de valet. Ideal para ejecutivos.");
        spot3.setAvailability(true);

        // Spot 4
        ParkingSpot spot4 = new ParkingSpot();
        spot4.setId("spot_004");
        spot4.setTitle("Parking Vitacura Residencial");
        spot4.setAddress("Av. Vitacura 3500, Vitacura");
        spot4.setCommune("Vitacura");
        spot4.setLatitude(-33.3899);
        spot4.setLongitude(-70.5854);
        spot4.setPricePerMinute(800);
        spot4.setRating(4.7);
        spot4.setReviews(156);
        spot4.setImages(Arrays.asList(
            "https://images.unsplash.com/photo-1521898284481-fbb91b1370ee?w=500"
        ));
        spot4.setAmenities(Arrays.asList("Acceso residentes", "Seguridad 24/7", "Cubierto"));
        spot4.setDescription("Parking exclusivo para residentes con máxima seguridad.");
        spot4.setAvailability(true);

        // Spot 5
        ParkingSpot spot5 = new ParkingSpot();
        spot5.setId("spot_005");
        spot5.setTitle("Parking Macul Shopping");
        spot5.setAddress("Av. Macul 1800, Macul");
        spot5.setCommune("Macul");
        spot5.setLatitude(-33.4532);
        spot5.setLongitude(-70.5582);
        spot5.setPricePerMinute(400);
        spot5.setRating(4.5);
        spot5.setReviews(98);
        spot5.setImages(Arrays.asList(
            "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=500"
        ));
        spot5.setAmenities(Arrays.asList("Económico", "Iluminación", "Cámara"));
        spot5.setDescription("Estacionamiento económico y accesible para shopping diario.");
        spot5.setAvailability(true);

        spots.addAll(Arrays.asList(spot1, spot2, spot3, spot4, spot5));
        return spots;
    }
}
