package se.yrgo.client;

import java.util.List;

import org.springframework.context.support.ClassPathXmlApplicationContext;

import se.yrgo.dataaccess.CustomerDaoJdbcTemplateImpl;
import se.yrgo.domain.Customer;
import se.yrgo.services.CallHandlingService;
import se.yrgo.services.customers.CustomerManagementService;

public class SimpleClient {

    public static void main(String[] args) {

        ClassPathXmlApplicationContext container =
                new ClassPathXmlApplicationContext("application-annotation.xml");


        CustomerManagementService customerManagement =
                container.getBean(
                        "customerManagementServiceProductionImpl",
                        CustomerManagementService.class);

        CallHandlingService callHandlingService =
                container.getBean(
                        "callHandlingServiceImpl",
                        CallHandlingService.class);

        customerManagement.newCustomer(
                new Customer("OB74", "Fargo Ltd", "some notes"));

        customerManagement.newCustomer(
                new Customer("NV10", "North Ltd", "some other notes"));

        customerManagement.newCustomer(
                new Customer("RM210", "River Ltd", "some more notes"));

        List<Customer> customers =
                customerManagement.getAllCustomers();

        for (Customer customer : customers) {
            System.out.println(customer);
        }

        container.close();
    }
}