
package bankmanagement;

import bankmanagement.dao.AccountRequestDAO;
import bankmanagement.model.AccountRequest;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        AccountRequestDAO requestDAO = new AccountRequestDAO();

        System.out.println("================================");
        System.out.println("  ACCOUNT REQUEST DAO TEST");
        System.out.println("================================");

        // Test 1: Find request by ID
        System.out.println("\nTest 1: Find request by ID");

        AccountRequest requestById =
                requestDAO.findById(1L);

        if (requestById != null) {
            System.out.println("Request found:");
            System.out.println(requestById);
        } else {
            System.out.println("No request found with ID: 1");
        }

        // Test 2: Find requests by customer ID
        System.out.println("\nTest 2: Find requests by customer ID");

        List<AccountRequest> customerRequests =
                requestDAO.findByCustomerId(1L);

        if (customerRequests.isEmpty()) {
            System.out.println(
                    "No requests found for customer ID: 1"
            );
        } else {
            System.out.println(
                    "Requests found: " + customerRequests.size()
            );

            for (AccountRequest request : customerRequests) {
                System.out.println(request);
            }
        }

        // Test 3: Find all pending requests
        System.out.println("\nTest 3: Find pending requests");

        List<AccountRequest> pendingRequests =
                requestDAO.findPendingRequests();

        if (pendingRequests.isEmpty()) {
            System.out.println("No pending account requests found.");
        } else {
            System.out.println(
                    "Pending requests found: " + pendingRequests.size()
            );

            for (AccountRequest request : pendingRequests) {
                System.out.println(request);
            }
        }

        // Test 4: Check another request ID
        System.out.println("\nTest 4: Find request by another ID");

        AccountRequest requestByAnotherId =
                requestDAO.findById(999L);

        if (requestByAnotherId != null) {
            System.out.println(requestByAnotherId);
        } else {
            System.out.println("No request found with ID: 999");
        }

        System.out.println("\n================================");
        System.out.println(" ACCOUNT REQUEST DAO TEST FINISHED");
        System.out.println("================================");
    }
}
