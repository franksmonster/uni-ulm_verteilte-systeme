package aufgabe2;

public class Test {

    /**
     * Main method executing the test scenario.
     *
     * Starts the server and creates two clients.
     * Client 1 writes, updates and removes a key-value pair.
     * Client 2 reads the corresponding values to demonstrate
     * that subscription notifications keep its local cache up to date.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        SubRMIKVStore server = new SubRMIKVStore();

        CachedRMIClient client1 =
                new CachedRMIClient("localhost", 41337);

        CachedRMIClient client2 =
                new CachedRMIClient("localhost", 41337);

        client1.write("name", "Kylian Mbappé");

        System.out.println("Client 2 reads: " + client2.read("name"));

        client1.write("name", "Cristiano Ronaldo");

        System.out.println("Client 2 reads: " + client2.read("name"));

        client1.remove("name");

        System.out.println("Client 2 reads: " + client2.read("name"));
    }
}