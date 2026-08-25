import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

//BOOK CLASS
class Book {
    private int bookId;
    private String title;
    private String author;
    private String isbn;
    private int totalCopies;
    private int availableCopies;
    private double price;

    public Book(int bookId, String title, String author, String isbn, int totalCopies, double price) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
        this.price = price;
    }

    //Getting a book's details
    public int getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public double getPrice() {
        return price;
    }

    // Book borrowing logic
    public boolean borrowBook() {
        if (availableCopies > 0) {
            availableCopies--;
            return true;
        }
        return false;
    }

    public void returnBook() {
        if (availableCopies < totalCopies) {
            availableCopies++;
        }
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Title: %s | Author: %s | ISBN: %s | Available: %d/%d",
                bookId, title, author, isbn, availableCopies, totalCopies);
    }
}

//ABSTRACT USER CLASS 
abstract class User {
    protected int userId;
    protected String name;
    protected String email;
    protected String phoneNumber;
    protected LocalDate enrollmentDate;
    protected List<BorrowRecord> borrowHistory;

    public User(int userId, String name, String email, String phoneNumber) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.enrollmentDate = LocalDate.now();
        this.borrowHistory = new ArrayList<>();
    }

    // Get User Details
    public int getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public List<BorrowRecord> getBorrowHistory() {
        return borrowHistory;
    }

    // Setters
    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    // Add borrow record
    public void addBorrowRecord(BorrowRecord record) {
        borrowHistory.add(record);
    }

    abstract public String getUserType();

    //fine calculation based on user type
    abstract public double calculateFine(LocalDate returnDate, LocalDate dueDate);

    @Override
    public String toString() {
        return String.format("ID: %d | Name: %s | Type: %s | Email: %s | Phone: %s",
                userId, name, getUserType(), email, phoneNumber);
    }
}

// STUDENT CLASS 
class Student extends User {
    private String rollNumber;
    private String department;
    private int semester;
    private static final int BORROW_LIMIT = 3;
    private static final int BORROW_DURATION_DAYS = 14;
    private static final double FINE_PER_DAY = 10.0; // Rs. 10 per day

    public Student(int userId, String name, String email, String phoneNumber,
                   String rollNumber, String department, int semester) {
        super(userId, name, email, phoneNumber);
        this.rollNumber = rollNumber;
        this.department = department;
        this.semester = semester;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public String getDepartment() {
        return department;
    }

    public int getSemester() {
        return semester;
    }

    public int getBorrowLimit() {
        return BORROW_LIMIT;
    }

    public int getBorrowDurationDays() {
        return BORROW_DURATION_DAYS;
    }

    public int getCurrentBorrowCount() {
        return (int) borrowHistory.stream()
                .filter(record -> record.getReturnDate() == null)
                .count();
    }

    @Override
    public String getUserType() {
        return "STUDENT";
    }

    @Override
    public double calculateFine(LocalDate returnDate, LocalDate dueDate) {
        if (returnDate.isAfter(dueDate)) {
            long daysLate = ChronoUnit.DAYS.between(dueDate, returnDate);
            return daysLate * FINE_PER_DAY;
        }
        return 0.0;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Roll: %s | Department: %s | Semester: %d",
                rollNumber, department, semester);
    }
}

//TEACHER CLASS
class Teacher extends User {
    private String employeeId;
    private String subject;
    private static final int BORROW_LIMIT = 5;
    private static final int BORROW_DURATION_DAYS = 21;
    private static final double FINE_PER_DAY = 5.0; // Rs. 5 per day (less than students)

    public Teacher(int userId, String name, String email, String phoneNumber,
                   String employeeId, String subject) {
        super(userId, name, email, phoneNumber);
        this.employeeId = employeeId;
        this.subject = subject;

    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getSubject() {
        return subject;
    }

    public int getBorrowLimit() {
        return BORROW_LIMIT;
    }

    public int getBorrowDurationDays() {
        return BORROW_DURATION_DAYS;
    }

    public int getCurrentBorrowCount() {
        return (int) borrowHistory.stream()
                .filter(record -> record.getReturnDate() == null)
                .count();
    }

    @Override
    public String getUserType() {
        return "TEACHER";
    }

    @Override
    public double calculateFine(LocalDate returnDate, LocalDate dueDate) {
        if (returnDate.isAfter(dueDate)) {
            long daysLate = ChronoUnit.DAYS.between(dueDate, returnDate);
            return daysLate * FINE_PER_DAY;
        }
        return 0.0;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Employee ID: %s | Subject: %s",
                employeeId, subject);
    }
}

// BORROW RECORD CLASS
class BorrowRecord {
    private int recordId;
    private User user;
    private Book book;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private double fineAmount;
    private static int recordCounter = 1000;

    public BorrowRecord(User user, Book book, int borrowDurationDays) {
        this.recordId = ++recordCounter;
        this.user = user;
        this.book = book;
        this.borrowDate = LocalDate.now();
        this.dueDate = borrowDate.plusDays(borrowDurationDays);
        this.returnDate = null;
        this.fineAmount = 0.0;
    }

    
    public int getRecordId() {
        return recordId;
    }

    public User getUser() {
        return user;
    }

    public Book getBook() {
        return book;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public double getFineAmount() {
        return fineAmount;
    }

    public void returnBookRecord(double fine) {
        this.returnDate = LocalDate.now();
        this.fineAmount = fine;
    }

    public boolean isOverdue() {
        return returnDate == null && LocalDate.now().isAfter(dueDate);
    }

    @Override
    public String toString() {
        String returnInfo = returnDate != null ? returnDate.toString() : "Not Returned";
        String fineInfo = fineAmount > 0 ? String.format("| Fine: Rs. %.2f", fineAmount) : "| No Fine";
        return String.format("Record ID: %d | User: %s | Book: %s | Borrowed: %s | Due: %s | Returned: %s %s",
                recordId, user.getName(), book.getTitle(), borrowDate, dueDate, returnInfo, fineInfo);
    }
}

//  LIBRARY CLASS
class Library {
    private String libraryName;
    private List<Book> books;
    private List<User> users;
    private List<BorrowRecord> borrowRecords;

    public Library(String libraryName) {
        this.libraryName = libraryName;
        this.books = new ArrayList<>();
        this.users = new ArrayList<>();
        this.borrowRecords = new ArrayList<>();
    }

    // Book Management
    public void addBook(Book book) {
        books.add(book);
    }

    public Book findBookById(int bookId) {
        return books.stream().filter(b -> b.getBookId() == bookId).findFirst().orElse(null);
    }

    public List<Book> findBooksByAuthor(String author) {
        List<Book> result = new ArrayList<>();
        for (Book book : books) {
            if (book.getAuthor().equalsIgnoreCase(author)) {
                result.add(book);
            }
        }
        return result;
    }

    public List<Book> findBooksByTitle(String title) {
        List<Book> result = new ArrayList<>();
        for (Book book : books) {
            if (book.getTitle().toLowerCase().contains(title.toLowerCase())) {
                result.add(book);
            }
        }
        return result;
    }

    // User Management
    public void registerUser(User user) {
        users.add(user);
    }

    public User findUserById(int userId) {
        return users.stream().filter(u -> u.getUserId() == userId).findFirst().orElse(null);
    }

    // Borrow and Return Logic
    public boolean borrowBook(int userId, int bookId) {
        User user = findUserById(userId);
        Book book = findBookById(bookId);

        if (user == null || book == null) {
            System.out.println("Invalid User ID or Book ID!");
            return false;
        }

        // Check borrow limit
        int currentBorrow;
        int borrowLimit;
        int borrowDuration;

        if (user instanceof Student) {
            Student student = (Student) user;
            currentBorrow = student.getCurrentBorrowCount();
            borrowLimit = student.getBorrowLimit();
            borrowDuration = student.getBorrowDurationDays();
        } else if (user instanceof Teacher) {
            Teacher teacher = (Teacher) user;
            currentBorrow = teacher.getCurrentBorrowCount();
            borrowLimit = teacher.getBorrowLimit();
            borrowDuration = teacher.getBorrowDurationDays();
        } else {
            System.out.println("Unknown user type!");
            return false;
        }

        if (currentBorrow >= borrowLimit) {
            System.out.println("Borrow limit reached for this user!");
            return false;
        }

        if (!book.borrowBook()) {
            System.out.println("Book not available!");
            return false;
        }

        BorrowRecord record = new BorrowRecord(user, book, borrowDuration);
        borrowRecords.add(record);
        user.addBorrowRecord(record);

        System.out.println("Book borrowed successfully!");
        System.out.println("Due Date: " + record.getDueDate());
        return true;
    }

    public boolean returnBook(int userId, int bookId) {
        User user = findUserById(userId);
        Book book = findBookById(bookId);

        if (user == null || book == null) {
            System.out.println("Invalid User ID or Book ID!");
            return false;
        }

        // Find active borrow record
        BorrowRecord record = null;
        for (BorrowRecord r : borrowRecords) {
            if (r.getUser().getUserId() == userId && 
                r.getBook().getBookId() == bookId && 
                r.getReturnDate() == null) {
                record = r;
                break;
            }
        }

        if (record == null) {
            System.out.println("No active borrow record found!");
            return false;
        }

        double fine = user.calculateFine(LocalDate.now(), record.getDueDate());
        record.returnBookRecord(fine);
        book.returnBook();

        System.out.println("Book returned successfully!");
        if (fine > 0) {
            System.out.println("Fine Amount: Rs. " + fine);
        } else {
            System.out.println(" No fine charged!");
        }
        return true;
    }

    public List<BorrowRecord> getAllBorrowRecords() {
        return borrowRecords;
    }

    public List<BorrowRecord> getOverdueBooks() {
        List<BorrowRecord> overdueBooks = new ArrayList<>();
        for (BorrowRecord record : borrowRecords) {
            if (record.isOverdue()) {
                overdueBooks.add(record);
            }
        }
        return overdueBooks;
    }

    public List<Book> getAllBooks() {
        return books;
    }

    public List<User> getAllUsers() {
        return users;
    }

    public String getLibraryName() {
        return libraryName;
    }
}

//  RECEPTION/DASHBOARD CLASS 
class ReceptionDashboard {
    private Library library;

    public ReceptionDashboard(Library library) {
        this.library = library;
    }

    public void displayWelcome() {
        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║         " + library.getLibraryName().toUpperCase() + " - RECEPTION DASHBOARD        ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝\n");
    }

    public void displayMenu() {
        System.out.println("\n┌─────────────────────────────────────────┐");
        System.out.println("│           MAIN MENU                     │");
        System.out.println("├─────────────────────────────────────────┤");
        System.out.println("│ 1. Register Student                     │");
        System.out.println("│ 2. Register Teacher                     │");
        System.out.println("│ 3. Add Book to Library                  │");
        System.out.println("│ 4. Borrow Book                          │");
        System.out.println("│ 5. Return Book                          │");
        System.out.println("│ 6. Search Book by Title                 │");
        System.out.println("│ 7. Search Books by Author               │");
        System.out.println("│ 8. View All Books                       │");
        System.out.println("│ 9. View All Users                       │");
        System.out.println("│ 10. View Borrow Records                 │");
        System.out.println("│ 11. View Overdue Books                  │");
        System.out.println("│ 12. View User Borrow History            │");
        System.out.println("│ 0. Exit                                 │");
        System.out.println("└─────────────────────────────────────────┘");
        System.out.print("Enter your choice: ");
    }

    public void displayAllBooks() {
        System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("                            ALL BOOKS IN LIBRARY                         ");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        List<Book> books = library.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("No books in library!");
        } else {
            for (Book book : books) {
                System.out.println(book);
            }
        }
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
    }

    public void displayAllUsers() {
        System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("                           ALL REGISTERED USERS                         ");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        List<User> users = library.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("No users registered!");
        } else {
            for (User user : users) {
                System.out.println(user);
            }
        }
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
    }

    public void displayBorrowRecords() {
        System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("                        ALL BORROW RECORDS                             ");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        List<BorrowRecord> records = library.getAllBorrowRecords();
        if (records.isEmpty()) {
            System.out.println("No borrow records!");
        } else {
            for (BorrowRecord record : records) {
                System.out.println(record);
            }
        }
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
    }

    public void displayOverdueBooks() {
        System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("                          OVERDUE BOOKS                                 ");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        List<BorrowRecord> overdueBooks = library.getOverdueBooks();
        if (overdueBooks.isEmpty()) {
            System.out.println("✓ No overdue books!");
        } else {
            System.out.println("ALERT! Following books are overdue:\n");
            for (BorrowRecord record : overdueBooks) {
                long daysOverdue = ChronoUnit.DAYS.between(record.getDueDate(), LocalDate.now());
                System.out.println(record);
                System.out.println("    Days Overdue: " + daysOverdue + "\n");
            }
        }
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
    }

    public void displayUserBorrowHistory(int userId) {
        User user = library.findUserById(userId);
        if (user == null) {
            System.out.println("User not found!");
            return;
        }

        System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("BORROW HISTORY FOR: " + user.getName() + " (" + user.getUserType() + ")");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        List<BorrowRecord> history = user.getBorrowHistory();
        if (history.isEmpty()) {
            System.out.println("No borrow history!");
        } else {
            for (BorrowRecord record : history) {
                System.out.println(record);
            }
        }
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
    }
}

//  MAIN CLASS
public class LibraryManagementSystem {
    public static void main(String[] args) {
        // Create Library
        Library library = new Library("NHS Library");
        ReceptionDashboard dashboard = new ReceptionDashboard(library);

        // Add sample books
        library.addBook(new Book(101, "Java Programming", "Herbert Schildt", "978-0-13-110281-0", 5, 599.99));
        library.addBook(new Book(102, "Clean Code", "Robert C. Martin", "978-0-13-235088-4", 3, 699.99));
        library.addBook(new Book(103, "Design Patterns", "Gang of Four", "978-0-20-163361-0", 4, 799.99));
        library.addBook(new Book(104, "The C Programming Language", "Kernighan & Ritchie", "978-0-13-110362-7", 2, 549.99));
        library.addBook(new Book(105, "Algorithms", "Cormen, Leiserson, Rivest, Stein", "978-0-26-203384-8", 3, 899.99));

        // Register sample users
        library.registerUser(new Student(1001, "Anshuman Dey", "anshuman@college.edu", "9876543210", "CSE-001", "CSE", 4));
        library.registerUser(new Student(1002, "Priya Singh", "priya@college.edu", "9876543211", "CSE-002", "CSE", 3));
        library.registerUser(new Teacher(2001, "Dr. Rajesh Kumar", "rajesh@college.edu", "9876543220", "EMP-001", "Computer Science"));
        library.registerUser(new Teacher(2002, "Prof. Meera Sharma", "meera@college.edu", "9876543221", "EMP-002", "Data Science"));

        // Interactive Menu
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        dashboard.displayWelcome();

        while (running) {
            dashboard.displayMenu();
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    System.out.print("\nEnter User ID: ");
                    int userId = scanner.nextInt();
                    scanner.nextLine();
                    System.out.print("Enter Name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter Email: ");
                    String email = scanner.nextLine();
                    System.out.print("Enter Phone: ");
                    String phone = scanner.nextLine();
                    System.out.print("Enter Roll Number: ");
                    String rollNumber = scanner.nextLine();
                    System.out.print("Enter Department: ");
                    String department = scanner.nextLine();
                    System.out.print("Enter Semester: ");
                    int semester = scanner.nextInt();
                    scanner.nextLine();

                    Student student = new Student(userId, name, email, phone, rollNumber, department, semester);
                    library.registerUser(student);
                    System.out.println("Student registered successfully!");
                    break;

                case 2:
                    System.out.print("\nEnter User ID: ");
                    userId = scanner.nextInt();
                    scanner.nextLine();
                    System.out.print("Enter Name: ");
                    name = scanner.nextLine();
                    System.out.print("Enter Email: ");
                    email = scanner.nextLine();
                    System.out.print("Enter Phone: ");
                    phone = scanner.nextLine();
                    System.out.print("Enter Employee ID: ");
                    String employeeId = scanner.nextLine();
                    System.out.print("Enter Subject: ");
                    String subject = scanner.nextLine();

                    Teacher teacher = new Teacher(userId, name, email, phone, employeeId, subject);
                    library.registerUser(teacher);
                    System.out.println("Teacher registered successfully!");
                    break;

                case 3:
                    System.out.print("\nEnter Book ID: ");
                    int bookId = scanner.nextInt();
                    scanner.nextLine();
                    System.out.print("Enter Title: ");
                    String title = scanner.nextLine();
                    System.out.print("Enter Author: ");
                    String author = scanner.nextLine();
                    System.out.print("Enter ISBN: ");
                    String isbn = scanner.nextLine();
                    System.out.print("Enter Total Copies: ");
                    int totalCopies = scanner.nextInt();
                    System.out.print("Enter Price: ");
                    double price = scanner.nextDouble();
                    scanner.nextLine();

                    Book book = new Book(bookId, title, author, isbn, totalCopies, price);
                    library.addBook(book);
                    System.out.println(" Book added successfully!");
                    break;

                case 4:
                    System.out.print("\nEnter User ID: ");
                    userId = scanner.nextInt();
                    System.out.print("Enter Book ID: ");
                    bookId = scanner.nextInt();
                    scanner.nextLine();
                    library.borrowBook(userId, bookId);
                    break;

                case 5:
                    System.out.print("\nEnter User ID: ");
                    userId = scanner.nextInt();
                    System.out.print("Enter Book ID: ");
                    bookId = scanner.nextInt();
                    scanner.nextLine();
                    library.returnBook(userId, bookId);
                    break;

                case 6:
                    System.out.print("\nEnter Book Title (or partial): ");
                    String searchTitle = scanner.nextLine();
                    List<Book> foundBooks = library.findBooksByTitle(searchTitle);
                    System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                    if (foundBooks.isEmpty()) {
                        System.out.println("No books found!");
                    } else {
                        for (Book b : foundBooks) {
                            System.out.println(b);
                        }
                    }
                    System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
                    break;

                case 7:
                    System.out.print("\nEnter Author Name: ");
                    String authorName = scanner.nextLine();
                    List<Book> authorBooks = library.findBooksByAuthor(authorName);
                    System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                    if (authorBooks.isEmpty()) {
                        System.out.println("No books by this author!");
                    } else {
                        for (Book b : authorBooks) {
                            System.out.println(b);
                        }
                    }
                    System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
                    break;

                case 8:
                    dashboard.displayAllBooks();
                    break;

                case 9:
                    dashboard.displayAllUsers();
                    break;

                case 10:
                    dashboard.displayBorrowRecords();
                    break;

                case 11:
                    dashboard.displayOverdueBooks();
                    break;

                case 12:
                    System.out.print("\nEnter User ID: ");
                    userId = scanner.nextInt();
                    scanner.nextLine();
                    dashboard.displayUserBorrowHistory(userId);
                    break;

                case 0:
                    System.out.println("\n╔════════════════════════════════════════╗");
                    System.out.println("  ║  Thank you for using Library System!   ║");
                    System.out.println("  ║           Goodbye!                     ║");
                    System.out.println("  ╚════════════════════════════════════════╝\n");
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }

        scanner.close();
    }
}