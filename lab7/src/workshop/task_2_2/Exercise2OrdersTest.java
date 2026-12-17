package workshop.task_2_2;

import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;

/**
 * Created by olenasyrota on 6/28/16.
 */
public class Exercise2OrdersTest extends CompanyDomain {

    @Test
    public void totalOrderValuesByCity() {
        Map<String, Double> map = this.company.getCustomers().stream()
                .collect(Collectors.groupingBy(
                        Customer::getCity,
                        Collectors.summingDouble(Customer::getTotalOrderValue)
                ));

        assertEquals(2, map.size());
        assertEquals(446.25, map.get("London"), 0.0);
        assertEquals(857.0, map.get("Liphook"), 0.0);
    }

    @Test
    public void mostExpensiveItem() {
        Map<Double, List<Customer>> map = this.company.getCustomers().stream()
                .collect(Collectors.groupingBy(Customer::getMostExpensiveItemValue));

        Assert.assertEquals(2, map.size());
        Assert.assertEquals(2, map.entrySet().size());
        Assert.assertEquals(
                Arrays.asList(
                        this.company.getCustomerNamed("Fred"),
                        this.company.getCustomerNamed("Bill")),
                map.get(50.0));
    }
}
