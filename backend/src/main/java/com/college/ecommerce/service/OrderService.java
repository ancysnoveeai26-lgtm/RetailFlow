
package com.college.ecommerce.service;

import com.college.ecommerce.dto.*;
import com.college.ecommerce.entity.*;
import com.college.ecommerce.repository.*;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import java.math.*;
import java.util.*;

@Service
public class OrderService {

    private final SalesOrderRepository orders;
    private final CustomerRepository customers;
    private final ProductRepository products;
    private final OrderItemRepository items;

    public OrderService(
            SalesOrderRepository o,
            CustomerRepository c,
            ProductRepository p,
            OrderItemRepository i) {

        this.orders = o;
        this.customers = c;
        this.products = p;
        this.items = i;
    }

    private SalesOrder get(Long id) {
        return orders.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Order not found: " + id));
    }

    private void recalculate(SalesOrder order) {

        BigDecimal subtotal = order.getItems()
                .stream()
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal tax = subtotal
                .multiply(new BigDecimal("0.05"))
                .setScale(2, RoundingMode.HALF_UP);

        order.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        order.setTaxAmount(tax);

        order.setGrandTotal(
                subtotal.add(tax).setScale(2, RoundingMode.HALF_UP));
    }

    @Transactional
    public SalesOrder create(OrderRequest request) {

        Customer customer = customers.findById(request.getCustomerId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Customer not found"));

        SalesOrder order = new SalesOrder();

        order.setCustomer(customer);
        order.setOrderNumber("ORD-" + System.currentTimeMillis());

        for (OrderRequest.ItemRequest line : request.getItems()) {
            addLine(order, line.getProductId(), line.getQuantity());
        }

        recalculate(order);

        return orders.save(order);
    }

    private void addLine(
            SalesOrder order,
            Long productId,
            int quantity) {

        if (quantity < 1) {
            throw new IllegalArgumentException(
                    "Quantity must be at least 1");
        }

        Product product = products.findById(productId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Product not found: " + productId));

        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new IllegalArgumentException(
                    "Inactive product cannot be ordered");
        }

        OrderItem item = new OrderItem();

        item.setOrder(order);
        item.setProduct(product);
        item.setQuantity(quantity);
        item.setUnitPrice(product.getUnitPrice());

        item.setLineTotal(
                product.getUnitPrice()
                        .multiply(BigDecimal.valueOf(quantity))
                        .setScale(2, RoundingMode.HALF_UP));

        order.getItems().add(item);
    }

    @Transactional
    public SalesOrder addItem(Long orderId, ItemRequest req) {

        SalesOrder order = get(orderId);

        ensureDraft(order);

        addLine(order, req.getProductId(), req.getQuantity());

        recalculate(order);

        return orders.save(order);
    }

    @Transactional
    public OrderItem updateItem(Long itemId, ItemRequest req) {

        OrderItem item = items.findById(itemId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Order item not found"));

        SalesOrder order = item.getOrder();

        ensureDraft(order);

        Product product = products.findById(req.getProductId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Product not found"));

        if (req.getQuantity() < 1) {
            throw new IllegalArgumentException(
                    "Quantity must be at least 1");
        }

        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new IllegalArgumentException(
                    "Inactive product cannot be ordered");
        }

        item.setProduct(product);
        item.setQuantity(req.getQuantity());
        item.setUnitPrice(product.getUnitPrice());

        item.setLineTotal(
                product.getUnitPrice()
                        .multiply(BigDecimal.valueOf(req.getQuantity()))
                        .setScale(2, RoundingMode.HALF_UP));

        recalculate(order);

        orders.save(order);

        return item;
    }

    @Transactional
    public void deleteItem(Long itemId) {

        OrderItem item = items.findById(itemId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Order item not found"));

        SalesOrder order = item.getOrder();

        ensureDraft(order);

        order.getItems().remove(item);

        items.delete(item);

        recalculate(order);

        orders.save(order);
    }

    private void ensureDraft(SalesOrder order) {

        if (!"DRAFT".equals(order.getOrderStatus())) {
            throw new IllegalStateException(
                    "Only DRAFT orders can have their items edited");
        }
    }

    @Transactional
    public SalesOrder changeStatus(Long id, String status) {

        SalesOrder order = get(id);

        String next = status.toUpperCase(Locale.ROOT);

        if ("CONFIRMED".equals(next)
                && "DRAFT".equals(order.getOrderStatus())) {

            for (OrderItem item : order.getItems()) {

                if (item.getProduct().getStockQuantity()
                        < item.getQuantity()) {

                    throw new IllegalArgumentException(
                            "Insufficient stock for "
                                    + item.getProduct().getProductName());
                }
            }

            for (OrderItem item : order.getItems()) {

                item.getProduct().setStockQuantity(
                        item.getProduct().getStockQuantity()
                                - item.getQuantity());
            }

        } else if ("CANCELLED".equals(next)
                && "CONFIRMED".equals(order.getOrderStatus())) {

            for (OrderItem item : order.getItems()) {

                item.getProduct().setStockQuantity(
                        item.getProduct().getStockQuantity()
                                + item.getQuantity());
            }

        } else if (!"DRAFT".equals(next)
                && !"CONFIRMED".equals(next)
                && !"CANCELLED".equals(next)
                && !"FULFILLED".equals(next)) {

            throw new IllegalArgumentException(
                    "Status must be DRAFT, CONFIRMED, FULFILLED or CANCELLED");
        }

        order.setOrderStatus(next);

        return orders.save(order);
    }

    @Transactional
    public void delete(Long id) {

        SalesOrder order = get(id);

        if (!"DRAFT".equals(order.getOrderStatus())) {
            throw new IllegalStateException(
                    "Only DRAFT orders can be deleted");
        }

        orders.delete(order);
    }
}
