import java.util.*;


interface Service {
    void startService();
}

class User {
    private int userId;
    private String name;
    private String email;

    public User(int userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
    }

    public int getUserId() {
        return userId;
    }
    public String getName() {
        return name;
    }
    public String getEmail() {
        return email;
    }
}

class Order {
    private int orderId;
    private int userId;
    private double amount;

    public Order(int orderId, int userId, double amount) {
        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
    }

    public int getOrderId() {
        return orderId;
    }
    public int getUserId() {
        return userId;
    }
    public double getAmount() {
        return amount;
    }
}


class UserNotFoundException extends Exception {
    public UserNotFoundException(String msg) {
        super(msg);
    }
}

class UserService implements Service {
    private Map<Integer, User> users = new HashMap<>();

    public void addUser(User user) {
        users.put(user.getUserId(), user);
        System.out.println("User added successfully!");
    }

    public User getUser(int id) throws UserNotFoundException {
        if (!users.containsKey(id)) {
            throw new UserNotFoundException("User not found!");
        }
        return users.get(id);
    }

    @Override
    public void startService() {
        System.out.println("User Service Started");
    }
}

class PaymentService implements Service {
    public boolean processPayment(Order order) {
        System.out.println("Processing payment for Rs." + order.getAmount());
        return true;
    }

    @Override
    public void startService() {
        System.out.println("Payment Service Started");
    }
}

class NotificationService implements Service {
    public void sendNotification(String msg) {
        System.out.println("Notification: " + msg);
    }

    @Override
    public void startService() {
        System.out.println("Notification Service Started");
    }
}

class OrderService implements Service {
    private Map<Integer, Order> orders = new HashMap<>();
    private PaymentService paymentService;
    private NotificationService notificationService;

    public OrderService(PaymentService ps, NotificationService ns) {
        this.paymentService = ps;
        this.notificationService = ns;
    }

    public void createOrder(Order order) {
        try {
            orders.put(order.getOrderId(), order);
            System.out.println("Order Created!");

            boolean status = paymentService.processPayment(order);

            if (status) {
                notificationService.sendNotification("Order Successful!");
            } else {
                throw new Exception("Payment Failed!");
            }

        } catch (Exception e) {
            notificationService.sendNotification("Error: " + e.getMessage());
        }
    }

    @Override
    public void startService() {
        System.out.println("Order Service Started");
    }
}


public class Main {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("\n\n\t\t\tMicroService Simulation\t\t\t\n\n");

        UserService userService = new UserService();
        PaymentService paymentService = new PaymentService();
        NotificationService notificationService = new NotificationService();
        OrderService orderService = new OrderService(paymentService, notificationService);

        userService.startService();
        paymentService.startService();
        notificationService.startService();
        orderService.startService();

        while (true) {
            System.out.println("\n--- MENU ---");
            System.out.println("1. Add User");
            System.out.println("2. View User");
            System.out.println("3. Create Order");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();

            switch (choice) {

                case 1:
                    System.out.print("Enter ID: ");
                    int id = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();

                    System.out.print("Enter Email: ");
                    String email = sc.nextLine();

                    userService.addUser(new User(id, name, email));
                    break;

                case 2:
                    System.out.print("Enter User ID: ");
                    int uid = sc.nextInt();

                    try {
                        User u = userService.getUser(uid);  // ✅ FIXED HERE
                        System.out.println("User ID: " + u.getUserId());
                        System.out.println("Name: " + u.getName());
                        System.out.println("Email: " + u.getEmail());
                    } catch (UserNotFoundException e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case 3:
                    System.out.print("Enter Order ID: ");
                    int oid = sc.nextInt();

                    System.out.print("Enter User ID: ");
                    int ouid = sc.nextInt();

                    System.out.print("Enter Amount: ");
                    double amt = sc.nextDouble();

                    try {
                        // check if user exists before creating order
                        userService.getUser(ouid);

                        orderService.createOrder(new Order(oid, ouid, amt));
                    } catch (UserNotFoundException e) {
                        System.out.println("Cannot create order: " + e.getMessage());
                    }

                    break;

                case 4:
                    System.out.println("Exiting...");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}
