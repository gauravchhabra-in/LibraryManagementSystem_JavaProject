import java.io.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class LibraryManagementSystem {
    static class Book {
        String id, title, author;
        boolean isAvailable;

        Book(String id, String title, String author) {
            this.id = id;
            this.title = title;
            this.author = author;
            this.isAvailable = true;
        }

        @Override
        public String toString() {
            return String.format("ID: %s | Title: %s | Author: %s | Available: %s",
                    id, title, author, isAvailable ? "Yes" : "No");
        }

        String toFileString() {
            return id + "," + title + "," + author + "," + isAvailable;
        }
    }

    static class User {
        String id, name;
        Map<String, LocalDate> issuedBooks = new HashMap<>();
        Map<String, LocalDate> returnedBooks = new HashMap<>();
        double fine = 0;

        User(String id, String name) {
            this.id = id;
            this.name = name;
        }

        void borrow(String bookId, LocalDate date) {
            issuedBooks.put(bookId, date);
        }

        void returnBook(String bookId, LocalDate returnDate) {
            LocalDate issueDate = issuedBooks.remove(bookId);
            returnedBooks.put(bookId, returnDate);
            long daysLate = ChronoUnit.DAYS.between(issueDate.plusDays(7), returnDate);
            if (daysLate > 0)
                fine += daysLate * 100;  // Penalty ₹100 per day
        }

        String toFileString() {
            return id + "," + name + "," + fine;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("ID: %s | Name: %s | Books Issued: %d | Fine: ₹%.2f",
                    id, name, issuedBooks.size(), fine));
            for (String bookId : issuedBooks.keySet()) {
                LocalDate issueDate = issuedBooks.get(bookId);
                sb.append(String.format("\n   Book ID: %s | Issue: %s | Due: %s",
                        bookId, issueDate, issueDate.plusDays(7)));
                if (returnedBooks.containsKey(bookId)) {
                    sb.append(" | Returned: ").append(returnedBooks.get(bookId));
                }
            }
            return sb.toString();
        }
    }

    static Scanner sc = new Scanner(System.in);
    static Map<String, Book> books = new HashMap<>();
    static Map<String, User> users = new HashMap<>();

    public static void main(String[] args) {
        loadFromFiles();
        while (true) {
            System.out.println("\n--- Library Management System ---");
            System.out.println("1. Add Book");
            System.out.println("2. Add User");
            System.out.println("3. Display Books");
            System.out.println("4. Display Users");
            System.out.println("5. Issue Book");
            System.out.println("6. Return Book");
            System.out.println("7. Exit");
            System.out.print("Enter choice: ");
            try {
                int ch = Integer.parseInt(sc.nextLine());
                switch (ch) {
                    case 1: addBook(); break;
                    case 2: addUser(); break;
                    case 3: displayBooks(); break;
                    case 4: displayUsers(); break;
                    case 5: issueBook(); break;
                    case 6: returnBook(); break;
                    case 7:
                        saveToFiles();
                        System.out.println("Exiting system. Goodbye!");
                        System.exit(0);
                    default: System.out.println("Invalid choice!");
                }
            } catch (Exception e) {
                System.out.println("Error: Enter a valid number.");
            }
        }
    }

    static void addBook() {
        System.out.print("Enter Book ID: ");
        String id = sc.nextLine();
        System.out.print("Enter Title: ");
        String title = sc.nextLine();
        System.out.print("Enter Author: ");
        String author = sc.nextLine();
        books.put(id, new Book(id, title, author));
        System.out.println("Book added.");
    }

    static void addUser() {
        System.out.print("Enter User ID: ");
        String id = sc.nextLine();
        System.out.print("Enter Name: ");
        String name = sc.nextLine();
        users.put(id, new User(id, name));
        System.out.println("User added.");
    }

    static void displayBooks() {
        if (books.isEmpty()) {
            System.out.println("No books found.");
            return;
        }
        System.out.println("\nBooks List:");
        books.values().forEach(System.out::println);
    }

    static void displayUsers() {
        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }
        System.out.println("\nUsers List:");
        users.values().forEach(System.out::println);
    }

    static void issueBook() {
        System.out.print("Enter User ID: ");
        String userId = sc.nextLine();
        System.out.print("Enter Book ID: ");
        String bookId = sc.nextLine();
        User user = users.get(userId);
        Book book = books.get(bookId);

        if (user == null || book == null) {
            System.out.println("User or book not found.");
            return;
        }

        if (!book.isAvailable) {
            System.out.println("Book already issued.");
            return;
        }

        LocalDate today = LocalDate.now();
        user.borrow(bookId, today);
        book.isAvailable = false;

        System.out.println("Book issued on: " + today);
        System.out.println("Due date: " + today.plusDays(7));
    }

    static void returnBook() {
        System.out.print("Enter User ID: ");
        String userId = sc.nextLine();
        System.out.print("Enter Book ID: ");
        String bookId = sc.nextLine();
        User user = users.get(userId);
        Book book = books.get(bookId);

        if (user == null || book == null) {
            System.out.println("User or book not found.");
            return;
        }

        if (book.isAvailable || !user.issuedBooks.containsKey(bookId)) {
            System.out.println("Book was not issued by this user.");
            return;
        }

        LocalDate returnDate = LocalDate.now();
        user.returnBook(bookId, returnDate);
        book.isAvailable = true;

        System.out.println("Book returned on: " + returnDate);
        long lateDays = ChronoUnit.DAYS.between(user.issuedBooks.getOrDefault(bookId, returnDate).plusDays(7), returnDate);
        if (lateDays > 0) {
            System.out.println("Returned late by " + lateDays + " day(s). Fine applied: ₹" + (lateDays * 100));
        } else {
            System.out.println("Returned on time. No fine.");
        }
    }

    static void saveToFiles() {
        try (PrintWriter bw = new PrintWriter("books.txt");
             PrintWriter uw = new PrintWriter("users.txt")) {

            for (Book b : books.values()) {
                bw.println(b.toFileString());
            }

            for (User u : users.values()) {
                uw.println(u.toFileString());
            }

        } catch (IOException e) {
            System.out.println("Error writing to files.");
        }
    }

    static void loadFromFiles() {
        try {
            File bookFile = new File("books.txt");
            if (bookFile.exists()) {
                Scanner s = new Scanner(bookFile);
                while (s.hasNextLine()) {
                    String[] data = s.nextLine().split(",");
                    Book b = new Book(data[0], data[1], data[2]);
                    b.isAvailable = Boolean.parseBoolean(data[3]);
                    books.put(b.id, b);
                }
                s.close();
            }

            File userFile = new File("users.txt");
            if (userFile.exists()) {
                Scanner s = new Scanner(userFile);
                while (s.hasNextLine()) {
                    String[] data = s.nextLine().split(",");
                    User u = new User(data[0], data[1]);
                    u.fine = Double.parseDouble(data[2]);
                    users.put(u.id, u);
                }
                s.close();
            }

        } catch (Exception e) {
            System.out.println("Error loading data from files.");
        }
    }
}