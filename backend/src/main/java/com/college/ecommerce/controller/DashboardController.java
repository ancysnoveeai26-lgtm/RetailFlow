
package com.college.ecommerce.controller;

import com.college.ecommerce.entity.SalesOrder;
import com.college.ecommerce.repository.SalesOrderRepository;
import com.college.ecommerce.repository.ProductRepository;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "http://localhost:4200")
public class DashboardController {

    private final SalesOrderRepository orderRepository;
    private final ProductRepository productRepository;

    public DashboardController(
            SalesOrderRepository orderRepository,
            ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    // Existing dashboard summary
    @GetMapping("/summary")
    public Map<String, Object> getSummary() {

        List<SalesOrder> orders = orderRepository.findAll();

        long totalOrders = orders.size();

        long pendingOrders = orders.stream()
                .filter(o -> "DRAFT".equals(o.getOrderStatus()))
                .count();

        long confirmedOrders = orders.stream()
                .filter(o -> "CONFIRMED".equals(o.getOrderStatus()))
                .count();

        long cancelledOrders = orders.stream()
                .filter(o -> "CANCELLED".equals(o.getOrderStatus()))
                .count();

        long fulfilledOrders = orders.stream()
                .filter(o -> "FULFILLED".equals(o.getOrderStatus()))
                .count();

        BigDecimal totalSales = orders.stream()
                .filter(o -> "CONFIRMED".equals(o.getOrderStatus())
                        || "FULFILLED".equals(o.getOrderStatus()))
                .map(o -> o.getGrandTotal() == null
                        ? BigDecimal.ZERO : o.getGrandTotal())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("totalOrders", totalOrders);
        result.put("pendingOrders", pendingOrders);
        result.put("confirmedOrders", confirmedOrders);
        result.put("cancelledOrders", cancelledOrders);
        result.put("fulfilledOrders", fulfilledOrders);
        result.put("totalSales", totalSales);
        result.put("totalProducts", productRepository.count());

        return result;
    }

    // Monthly sales for the latest 6 months
    @GetMapping("/monthly-sales")
    public List<Map<String, Object>> getMonthlySales() {

        List<SalesOrder> orders = orderRepository.findAll();

        YearMonth currentMonth = YearMonth.from(LocalDate.now());

        Map<YearMonth, BigDecimal> monthlyTotals = new HashMap<>();

        // Start with six months, including months with zero sales
        for (int i = 5; i >= 0; i--) {
            YearMonth month = currentMonth.minusMonths(i);
            monthlyTotals.put(month, BigDecimal.ZERO);
        }

        // Add confirmed and fulfilled orders
        for (SalesOrder order : orders) {

            String status = order.getOrderStatus();

            if (("CONFIRMED".equals(status)
                    || "FULFILLED".equals(status))
                    && order.getOrderDate() != null) {

                YearMonth orderMonth =
                        YearMonth.from(order.getOrderDate());

                if (monthlyTotals.containsKey(orderMonth)) {

                    BigDecimal amount = order.getGrandTotal() == null
                            ? BigDecimal.ZERO
                            : order.getGrandTotal();

                    monthlyTotals.put(
                            orderMonth,
                            monthlyTotals.get(orderMonth).add(amount)
                    );
                }
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MMM yyyy");

        for (Map.Entry<YearMonth, BigDecimal> entry
                : monthlyTotals.entrySet()) {
            // Entries are sorted below before returning
        }

        List<YearMonth> months =
                new ArrayList<>(monthlyTotals.keySet());

        Collections.sort(months);

        for (YearMonth month : months) {

            Map<String, Object> row = new LinkedHashMap<>();

            row.put("month", month.format(formatter));
            row.put("sales", monthlyTotals.get(month));

            result.add(row);
        }

        return result;
    }
}
