package se.yrgo.dataaccess;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import se.yrgo.domain.Call;
import se.yrgo.domain.Customer;

@Repository
public class CustomerDaoJdbcTemplateImpl implements CustomerDao {

    private JdbcTemplate jdbcTemplate;

    @Autowired
    public CustomerDaoJdbcTemplateImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        createTables();
    }

    @Override
    public void create(Customer customer) {
        String sql = "insert into customer values (?, ?, ?)";
        jdbcTemplate.update(sql,
                customer.getCustomerId(),
                customer.getCompanyName(),
                customer.getNotes());
    }

    @Override
    public Customer getById(String customerId) throws RecordNotFoundException {
        String sql = "select * from customer where customer_id = ?";
        List<Customer> customers =
                jdbcTemplate.query(sql, new CustomerMapper(), customerId);

        if (customers.isEmpty()) {
            throw new RecordNotFoundException();
        }

        return customers.get(0);
    }

    @Override
    public List<Customer> getByName(String name) {
        String sql = "select * from customer where company_name like ?";
        return jdbcTemplate.query(sql, new CustomerMapper(), "%" + name + "%");
    }

    @Override
    public void update(Customer customerToUpdate) throws RecordNotFoundException {
        String sql = "update customer set company_name = ?, notes = ? where customer_id = ?";

        int rowsUpdated = jdbcTemplate.update(sql,
                customerToUpdate.getCompanyName(),
                customerToUpdate.getNotes(),
                customerToUpdate.getCustomerId());

        if (rowsUpdated == 0) {
            throw new RecordNotFoundException();
        }
    }

    @Override
    public void delete(Customer oldCustomer) throws RecordNotFoundException {
        String sql = "delete from customer where customer_id = ?";

        int rowsDeleted = jdbcTemplate.update(sql, oldCustomer.getCustomerId());

        if (rowsDeleted == 0) {
            throw new RecordNotFoundException();
        }
    }

    @Override
    public List<Customer> getAllCustomers() {
        String sql = "select * from customer";
        return jdbcTemplate.query(sql, new CustomerMapper());
    }

    @Override
    public Customer getFullCustomerDetail(String customerId)
            throws RecordNotFoundException {

        Customer customer = getById(customerId);

        String sql = "select * from customer_call where customer_id = ?";
        List<Call> calls = jdbcTemplate.query(sql, new CallMapper(), customerId);

        customer.setCalls(calls);

        return customer;
    }

    @Override
    public void addCall(Call newCall, String customerId)
            throws RecordNotFoundException {

        getById(customerId);

        String sql = "insert into customer_call values (?, ?, ?)";

        jdbcTemplate.update(sql,
                newCall.getTimeAndDate(),
                newCall.getNotes(),
                customerId);
    }

    public void createTables() {
        jdbcTemplate.execute("drop table customer_call if exists");
        jdbcTemplate.execute("drop table customer if exists");

        jdbcTemplate.execute("create table customer (" +
                "customer_id varchar(20) primary key, " +
                "company_name varchar(100), " +
                "notes varchar(255))");

        jdbcTemplate.execute("create table customer_call (" +
                "time_and_date timestamp, " +
                "notes varchar(255), " +
                "customer_id varchar(20))");
    }

    private static class CustomerMapper implements RowMapper<Customer> {
        @Override
        public Customer mapRow(ResultSet rs, int rowNum) throws SQLException {
            String customerId = rs.getString("customer_id");
            String companyName = rs.getString("company_name");
            String notes = rs.getString("notes");

            return new Customer(customerId, companyName, notes);
        }
    }

    private static class CallMapper implements RowMapper<Call> {
        @Override
        public Call mapRow(ResultSet rs, int rowNum) throws SQLException {
            Call call = new Call();
            call.setTimeAndDate(rs.getTimestamp("time_and_date"));
            call.setNotes(rs.getString("notes"));
            return call;
        }
    }
}