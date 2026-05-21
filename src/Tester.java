import model.Customer;

public class Tester {
    public static void main(String[] args) {
        // Test 1: Testing a valid customer creation
        System.out.println("--- Test 1: Valid Customer ---");
        try {
            Customer customer = new Customer("first", "second", "j@domain.com");
            System.out.println("Success! Customer created successfully:");
            System.out.println(customer);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        System.out.println("\n-----------------------------------\n");

        // Test 2: Testing email validation with an invalid format
        System.out.println("--- Test 2: Invalid Email Expected to Fail ---");
        try {
            System.out.println("Attempting to create a customer with email: 'email'...");
            Customer invalidCustomer = new Customer("first", "second", "email");

            // If this line prints, our validation failed!
            System.out.println("Failure: The application allowed an invalid email format.");
        } catch (IllegalArgumentException e) {
            // This block SHOULD execute
            System.out.println("Success! Caught the expected exception:");
            System.out.println("Caught Exception: " + e.getMessage());
        }
    }
}