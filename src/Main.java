import java.io.*;
import java.util.*;

// ================= INTERFACE =================
interface Payable {
    double calculateTotal();
}

// ================= BASE CLASS =================
class Person {
    protected String name;

    public Person(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}

// ================= INHERITANCE =================
class User extends Person {
    private String userId;

    public User(String name, String userId) {
        super(name);
        this.userId = userId;
    }

    public String getUserId() {
        return userId;
    }
}

// ================= MOVIE CLASS =================
class Movie {
    private String movieId;
    private String title;
    private double price;

    public Movie(String movieId, String title, double price) {
        this.movieId = movieId;
        this.title = title;
        this.price = price;
    }

    public String getMovieId() { return movieId; }
    public String getTitle() { return title; }
    public double getPrice() { return price; }
}

// ================= BOOKING CLASS =================
class Booking implements Payable {
    private String bookingId;
    private User user;
    private Movie movie;
    private int seatNumber;
    private int quantity;

    public Booking(String bookingId, User user, Movie movie, int seatNumber, int quantity) {
        this.bookingId = bookingId;
        this.user = user;
        this.movie = movie;
        this.seatNumber = seatNumber;
        this.quantity = quantity;
    }

    // POLYMORPHISM (Overloading)
    public double calculateTotal(double discount) {
        return (movie.getPrice() * quantity) - discount;
    }

    // INTERFACE METHOD IMPLEMENTATION
    @Override
    public double calculateTotal() {
        return movie.getPrice() * quantity;
    }

    @Override
    public String toString() {
        return bookingId + "," + user.getName() + "," + movie.getTitle() +
                ",Seat:" + seatNumber + ",Qty:" + quantity +
                ",Total:" + calculateTotal();
    }
}

// ================= THREAD (OPTIONAL FEATURE) =================
class AutoRelease extends Thread {
    public void run() {
        try {
            Thread.sleep(10000);
            System.out.println("\n[System] Temporary seats released due to timeout.");
        } catch (InterruptedException e) {
            System.out.println("Thread interrupted.");
        }
    }
}

// ================= MAIN CLASS =================
public class Main {

    static Scanner sc = new Scanner(System.in);
    static List<Movie> movies = new ArrayList<>();
    static Set<Integer> bookedSeats = new HashSet<>();
    static int bookingCounter = 1000;

    public static void main(String[] args) {

        loadMovies();

        while (true) {
            System.out.println("\n===== MOVIE TICKET BOOKING SYSTEM =====");
            System.out.println("1. View Movies");
            System.out.println("2. Book Ticket");
            System.out.println("3. Exit");
            System.out.print("Choose option: ");

            int choice = sc.nextInt();

            switch (choice) {
                case 1 -> displayMovies();
                case 2 -> bookTicket();
                case 3 -> {
                    System.out.println("Thank you!");
                    System.exit(0);
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    // ================= LOAD MOVIES =================
    static void loadMovies() {
        movies.add(new Movie("M1", "Avengers", 500));
        movies.add(new Movie("M2", "Inception", 450));
        movies.add(new Movie("M3", "Interstellar", 400));
    }

    // ================= DISPLAY =================
    static void displayMovies() {
        for (Movie m : movies) {
            System.out.println(m.getMovieId() + " - " + m.getTitle() +
                    " (Price: Rs." + m.getPrice() + ")");
        }
    }

    // ================= BOOKING =================
    static void bookTicket() {
        try {
            sc.nextLine();
            System.out.print("Enter your name: ");
            String name = sc.nextLine();

            String userId = "U" + new Random().nextInt(9999);
            User user = new User(name, userId);

            displayMovies();
            System.out.print("Select movie ID: ");
            String movieId = sc.nextLine();

            Movie selectedMovie = null;
            for (Movie m : movies) {
                if (m.getMovieId().equalsIgnoreCase(movieId)) {
                    selectedMovie = m;
                    break;
                }
            }

            if (selectedMovie == null)
                throw new Exception("Movie not found!");

            System.out.print("Enter seat number (1-50): ");
            int seat = sc.nextInt();

            if (seat < 1 || seat > 50)
                throw new Exception("Invalid seat number!");

            if (bookedSeats.contains(seat))
                throw new Exception("Seat already booked!");

            System.out.print("Enter quantity: ");
            int qty = sc.nextInt();

            bookedSeats.add(seat);

            String bookingId = "B" + (++bookingCounter);

            Booking booking = new Booking(bookingId, user, selectedMovie, seat, qty);

            System.out.println("Total Price: Rs." + booking.calculateTotal());

            saveToFile(booking);

            System.out.println("Booking Successful! Booking ID: " + bookingId);

            // Start thread simulation
            AutoRelease thread = new AutoRelease();
            thread.start();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ================= FILE HANDLING =================
    static void saveToFile(Booking booking) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("bookings.txt", true))) {
            bw.write(booking.toString());
            bw.newLine();
        } catch (IOException e) {
            System.out.println("File error!");
        }
    }
}