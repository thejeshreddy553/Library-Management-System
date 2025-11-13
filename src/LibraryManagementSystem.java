import java.sql.*;
import java.util.Scanner;

public class LibraryManagementSystem {
    static Scanner sc = new Scanner(System.in);

    public static void addBook() {
        try (Connection con = DBConnection.getConnection()) {
            System.out.print("Enter title: ");
            String title = sc.nextLine();
            System.out.print("Enter author: ");
            String author = sc.nextLine();
            PreparedStatement ps = con.prepareStatement("INSERT INTO books(title, author, issued) VALUES (?, ?, 0)");
            ps.setString(1, title);
            ps.setString(2, author);
            ps.executeUpdate();
            System.out.println("Book added successfully!");
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void searchBook() {
        try (Connection con = DBConnection.getConnection()) {
            System.out.print("Enter keyword (title/author): ");
            String key = sc.nextLine();
            PreparedStatement ps = con.prepareStatement("SELECT * FROM books WHERE title LIKE ? OR author LIKE ?");
            ps.setString(1, "%" + key + "%");
            ps.setString(2, "%" + key + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                System.out.println(rs.getInt("id")+" | "+rs.getString("title")+" | "+rs.getString("author")+" | Issued: "+rs.getBoolean("issued"));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void issueBook() {
        try (Connection con = DBConnection.getConnection()) {
            System.out.print("Enter Book ID: ");
            int bid = Integer.parseInt(sc.nextLine());
            System.out.print("Enter Member ID: ");
            int mid = Integer.parseInt(sc.nextLine());

            PreparedStatement check = con.prepareStatement("SELECT issued FROM books WHERE id=?");
            check.setInt(1, bid);
            ResultSet rs = check.executeQuery();
            if (rs.next() && rs.getBoolean("issued")) {
                System.out.println("Book already issued!");
                return;
            }

            PreparedStatement ps = con.prepareStatement("INSERT INTO transactions(book_id, member_id, issue_date) VALUES (?, ?, NOW())");
            ps.setInt(1, bid);
            ps.setInt(2, mid);
            ps.executeUpdate();

            PreparedStatement upd = con.prepareStatement("UPDATE books SET issued=1 WHERE id=?");
            upd.setInt(1, bid);
            upd.executeUpdate();

            System.out.println("Book issued successfully!");
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void returnBook() {
        try (Connection con = DBConnection.getConnection()) {
            System.out.print("Enter Book ID: ");
            int bid = Integer.parseInt(sc.nextLine());

            PreparedStatement ps = con.prepareStatement(
                "UPDATE transactions SET return_date=NOW() WHERE book_id=? AND return_date IS NULL");
            ps.setInt(1, bid);
            ps.executeUpdate();

            PreparedStatement upd = con.prepareStatement("UPDATE books SET issued=0 WHERE id=?");
            upd.setInt(1, bid);
            upd.executeUpdate();

            System.out.println("Book returned successfully!");
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n1. Add Book\n2. Search Book\n3. Issue Book\n4. Return Book\n5. Exit");
            System.out.print("Enter choice: ");
            int ch = Integer.parseInt(sc.nextLine());

            switch (ch) {
                case 1: addBook(); break;
                case 2: searchBook(); break;
                case 3: issueBook(); break;
                case 4: returnBook(); break;
                case 5: return;
                default: System.out.println("Invalid option");
            }
        }
    }
}