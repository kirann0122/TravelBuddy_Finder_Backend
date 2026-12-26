package com.travelbuddy.config;

import com.travelbuddy.entity.*;
import com.travelbuddy.entity.enums.*;
import com.travelbuddy.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Runs once on an empty database: creates the admin account, a few demo travellers and the six sample
 * trips that used to live in the React file src/data/trips.js. Disable with app.seed.enabled=false.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    public static final String DEMO_PASSWORD = "Password@123";

    private final UserRepository userRepository;
    private final TripRepository tripRepository;
    private final JoinRequestRepository joinRequestRepository;
    private final SavedTripRepository savedTripRepository;
    private final NotificationRepository notificationRepository;
    private final ReportRepository reportRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;
    @Value("${app.admin.email}")
    private String adminEmail;
    @Value("${app.admin.password}")
    private String adminPassword;
    @Value("${app.admin.name:Travel Buddy Admin}")
    private String adminName;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        User admin = user(adminName, adminEmail, adminPassword, "Bengaluru, India", "Keeps the community safe.",
                Role.ADMIN, 0, 0, "Moderation");
        userRepository.save(admin);
        if (!seedEnabled) {
            log.info("Created admin account {} (demo data disabled)", adminEmail);
            return;
        }

        // ---- demo travellers (password for all: Password@123) ----
        User kiran = save(user("Kiran G V", "kiran@example.com", DEMO_PASSWORD, "Bengaluru, India",
                "Curious traveller who enjoys discovering new places, local food and meaningful conversations.",
                Role.USER, 4.9, 6, "Nature", "Photography", "Road trips", "Food", "Hiking"));
        User ananya = save(host("Ananya Rao", "ananya@example.com", 4.9, 18));
        User rahulM = save(host("Rahul Mehta", "rahul.mehta@example.com", 4.8, 14));
        User ishaan = save(host("Ishaan Kapoor", "ishaan@example.com", 5.0, 9));
        User meera = save(host("Meera Nair", "meera@example.com", 4.7, 11));
        User nisha = save(host("Nisha Thomas", "nisha@example.com", 4.8, 7));
        User arjun = save(host("Arjun Rao", "arjun@example.com", 4.9, 21));
        User rahulS = save(user("Rahul Sharma", "rahul.sharma@example.com", DEMO_PASSWORD, "Pune, India",
                "Weekend wanderer.", Role.USER, 0, 0, "Adventure"));
        User priya = save(user("Priya Menon", "priya@example.com", DEMO_PASSWORD, "Kochi, India",
                "Beaches, books and photography.", Role.USER, 0, 0, "Beach", "Photography"));
        User aarav = save(user("Aarav Shah", "aarav@example.com", DEMO_PASSWORD, "Mumbai, India",
                "Love exploring heritage cities.", Role.USER, 0, 0, "Culture", "History"));

        LocalDate today = LocalDate.now();

        // ---- the six trips from the original frontend sample data ----
        Trip coorg = trip(ananya, "Weekend in the Western Ghats", "Coorg, Karnataka", today.plusDays(10), 4,
                8000, 12000, 5, "Nature escape",
                "Coffee estates, misty mornings, waterfalls and slow travel. Looking for easy-going people who love nature and photography.",
                "https://images.unsplash.com/photo-1472396961693-142e6e269027?auto=format&fit=crop&w=1000&q=85",
                "Nature", "Photography", "Hiking");
        Trip jaipur = trip(rahulM, "Explore the Pink City", "Jaipur, Rajasthan", today.plusDays(14), 4,
                10000, 15000, 6, "Culture & heritage",
                "Discover forts, local markets, street food and beautiful architecture with a small group of curious travellers.",
                "https://images.unsplash.com/photo-1599661046827-dacff0c0f09a?auto=format&fit=crop&w=1000&q=85",
                "Culture", "Food", "History");
        Trip manali = trip(ishaan, "A Himalayan Escape", "Manali, Himachal Pradesh", today.plusDays(30), 6,
                15000, 20000, 4, "Adventure",
                "A scenic mountain trip with short hikes, cafes and breathtaking views. Beginners are welcome.",
                "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=1000&q=85",
                "Adventure", "Hiking", "Mountains");
        Trip gokarna = trip(meera, "Coastal Slow-Travel Days", "Gokarna, Karnataka", today.plusDays(21), 4,
                7000, 10000, 4, "Beach",
                "Beach walks, sunsets, local cafes and relaxed days by the sea.",
                "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1000&q=85",
                "Beach", "Food", "Photography");
        Trip ooty = trip(nisha, "Misty Mornings in the Hills", "Ooty, Tamil Nadu", today.plusDays(40), 4,
                9000, 13000, 5, "Nature escape",
                "Tea gardens, scenic train rides and relaxed walks through the hills.",
                "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=1000&q=85",
                "Nature", "Photography");
        Trip hyderabad = trip(arjun, "Food Trails & City Stories", "Hyderabad, Telangana", today.plusDays(46), 3,
                6000, 9000, 4, "Culture & heritage",
                "Explore old city lanes, historic landmarks and local food with a friendly small group.",
                "https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=1000&q=85",
                "Food", "Culture", "History");
        // a trip hosted by the demo user so the "Join requests" page has incoming requests
        Trip nandi = trip(kiran, "Sunrise Trek to Nandi Hills", "Nandi Hills, Karnataka", today.plusDays(7), 2,
                1500, 2500, 6, "Adventure",
                "Pre-dawn drive, a short trek and a sunrise above the clouds. Breakfast on the way back.",
                "https://images.unsplash.com/photo-1506905925346-21bda4d32df4?auto=format&fit=crop&w=1000&q=85",
                "Hiking", "Photography");
        tripRepository.saveAll(List.of(coorg, jaipur, manali, gokarna, ooty, hyderabad, nandi));

        // ---- join requests ----
        request(coorg, kiran, "Love misty mornings - count me in!", RequestStatus.ACCEPTED);
        request(jaipur, kiran, "Would love to explore the forts with the group.", RequestStatus.ACCEPTED);
        request(jaipur, aarav, "I would love to explore Jaipur with the group.", RequestStatus.ACCEPTED);
        request(gokarna, priya, "I enjoy beaches and photography. Can I join?", RequestStatus.ACCEPTED);
        request(gokarna, kiran, "Beach and cafes sound perfect.", RequestStatus.PENDING);
        request(ooty, aarav, "Tea gardens are on my bucket list.", RequestStatus.ACCEPTED);
        request(nandi, rahulS, "This trip looks amazing. I would love to join!", RequestStatus.PENDING);
        request(nandi, priya, "I enjoy sunrises and photography. Can I join?", RequestStatus.PENDING);
        request(nandi, aarav, "Count me in for the trek.", RequestStatus.ACCEPTED);

        // ---- saved trips for the demo user ----
        for (Trip t : List.of(jaipur, manali, gokarna)) {
            SavedTrip s = new SavedTrip();
            s.setUser(kiran);
            s.setTrip(t);
            savedTripRepository.save(s);
        }

        // ---- notifications for the demo user ----
        note(kiran, NotificationType.REQUEST_ACCEPTED, "Your request to join \"Explore the Pink City\" was accepted.", "/trip/" + jaipur.getId());
        note(kiran, NotificationType.JOIN_REQUEST, "Rahul Sharma requested to join your trip \"Sunrise Trek to Nandi Hills\".", "/join-requests");
        note(kiran, NotificationType.JOIN_REQUEST, "Priya Menon requested to join your trip \"Sunrise Trek to Nandi Hills\".", "/join-requests");
        note(kiran, NotificationType.INFO, "Your trip \"Sunrise Trek to Nandi Hills\" starts in 7 days.", "/dashboard");
        note(kiran, NotificationType.WELCOME, "Welcome to Travel Buddy Finder, Kiran! Complete your profile to improve your matches.", "/profile");

        // ---- moderation queue for the admin screen ----
        report(kiran, "Inappropriate message", "Received an unwanted message from another traveller.", ReportStatus.OPEN, rahulS.getId(), null);
        report(priya, "Suspicious trip listing", "The listing asks for payment outside the platform.", ReportStatus.UNDER_REVIEW, null, hyderabad.getId());
        report(aarav, "Profile impersonation", "Someone is using my name and photo.", ReportStatus.RESOLVED, null, null);
        report(rahulS, "Spam in trip description", "Repeated promotional links.", ReportStatus.OPEN, null, ooty.getId());

        log.info("Seeded demo data. Admin: {} | Demo traveller: kiran@example.com / {}", adminEmail, DEMO_PASSWORD);
    }

    // ---------- helpers ----------

    private User save(User u) {
        return userRepository.save(u);
    }

    private User host(String name, String email, double rating, int ratingCount) {
        return user(name, email, DEMO_PASSWORD, "India", "Trip host on Travel Buddy Finder.", Role.USER, rating,
                ratingCount, "Travel");
    }

    private User user(String name, String email, String rawPassword, String location, String bio, Role role,
                      double rating, int ratingCount, String... interests) {
        User u = new User();
        u.setFullName(name);
        u.setEmail(email.toLowerCase());
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setLocation(location);
        u.setBio(bio);
        u.setRole(role);
        u.setRatingAverage(rating);
        u.setRatingCount(ratingCount);
        u.getInterests().addAll(List.of(interests));
        return u;
    }

    private Trip trip(User host, String title, String destination, LocalDate start, int days, int min, int max,
                      int capacity, String category, String description, String image, String... interests) {
        Trip t = new Trip();
        t.setHost(host);
        t.setTitle(title);
        t.setDestination(destination);
        t.setStartDate(start);
        t.setEndDate(start.plusDays(days - 1L));
        t.setBudgetMin(min);
        t.setBudgetMax(max);
        t.setCapacity(capacity);
        t.setCategory(category);
        t.setDescription(description);
        t.setImageUrl(image);
        t.setStatus(TripStatus.PUBLISHED);
        t.getInterests().addAll(List.of(interests));
        return t;
    }

    private void request(Trip trip, User user, String message, RequestStatus status) {
        JoinRequest jr = new JoinRequest();
        jr.setTrip(trip);
        jr.setRequester(user);
        jr.setMessage(message);
        jr.setStatus(status);
        if (status != RequestStatus.PENDING) {
            jr.setRespondedAt(java.time.Instant.now());
        }
        joinRequestRepository.save(jr);
    }

    private void note(User user, NotificationType type, String message, String link) {
        Notification n = new Notification();
        n.setUser(user);
        n.setType(type);
        n.setMessage(message);
        n.setLink(link);
        notificationRepository.save(n);
    }

    private void report(User reporter, String reason, String description, ReportStatus status, Long targetUser,
                        Long targetTrip) {
        Report r = new Report();
        r.setReporter(reporter);
        r.setReason(reason);
        r.setDescription(description);
        r.setStatus(status);
        r.setTargetUserId(targetUser);
        r.setTargetTripId(targetTrip);
        if (status == ReportStatus.RESOLVED) {
            r.setResolvedAt(java.time.Instant.now());
        }
        reportRepository.save(r);
    }
}
