package com.study.hpdts;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.security.Key;
import java.util.*;


class OrderItems{
    int product_id;
    String product_name;
    int quantity;
    double unit_price;
}

class OrderDetails {
     int order_id;
     int seller_id;
     String seller_name;
     List<OrderItems> order_items = new ArrayList<>();
     double total;
     public String toString(){
         return "Order_id: " + order_id + ", total: " + total;
     }
}

class Seller{
    int seller_id;
    double total;

    public String toString(){
        return "Seller_id: " + seller_id + "; total: " + total;
    }
}

class Product{
    String product_category;
    int quantity;

    public Product(String product_category, int quantity){
        this.product_category = product_category;
        this.quantity = quantity;
    }

    public String toString(){
        return "Product Category: " + product_category + "; Quantity: " + quantity;
    }
}

class CustomerAvg{
    int customer_id;
    int qty;
    double total;
    public CustomerAvg(int customer_id, int qty, double total){
        this.customer_id = customer_id;
        this.qty = qty;
        this.total = total;
    }

    public String toString(){
        return "Customer_id: " + customer_id + ", qty: " + qty + ", total: " + total;
    }
}

public class top {
/*
    private static final Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256);

    public static String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 3600_000)) // 1 hour
                .signWith(key)
                .compact();
    }

    public static boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }*/

    public static void main( String[] args ) throws IOException {
       // System.out.println("free");
        String urlString = "https://topt.al/kjcmWA";
        URL url = new URL(urlString);
        URLConnection connection = url.openConnection();

        BufferedReader bf = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        StringBuilder lines = new StringBuilder();
        String line = "";
        //System.out.println("--- Response Body ---");
        while ((line = bf.readLine()) != null) {
            lines.append(line);
        }
        JSONArray ja = new JSONArray(lines.toString());
        List<OrderDetails> order_details = new ArrayList<>();
        List<Seller> sellers = new ArrayList<>();
        Map<Integer, Double> map_seller  = new HashMap<>();
        Map<String, Integer> product_category_qty = new HashMap<>();
        Map<Integer, CustomerAvg> customer_totals = new HashMap<>();

        for (int i = 0; i < ja.length(); i++){
            JSONObject jObject = ja.getJSONObject(i);
            OrderDetails detail = new OrderDetails();
            detail.order_id = (int) jObject.get("order_id");
            detail.seller_id = (int) jObject.get("seller_id");
            detail.seller_name = jObject.get("seller_name").toString();

            Seller seller = new Seller();
            seller.seller_id = detail.seller_id;

         //   System.out.println("oder_id: " + jObject.get("order_id"));
            JSONArray items = (JSONArray) jObject.get("order_items");
            //System.out.println("items: " +items);
            double total_amount = 0;
            int sumQty = 0;
            for (int k = 0; k < items.length(); k++) {
                JSONObject item = items.getJSONObject(k);
                OrderItems or_item = new OrderItems();
                or_item.product_id = (int) item.get("product_id");
                or_item.product_name = item.get("product_name").toString();
                or_item.quantity = (int) item.get("quantity");
                or_item.unit_price = item.getDouble("unit_price");
                detail.order_items.add(or_item);
                String product_category = item.get("product_category").toString();
                int prev_qty = product_category_qty.getOrDefault(product_category, 0);
                product_category_qty.put(product_category, prev_qty + or_item.quantity);

                total_amount+= (or_item.quantity *  or_item.unit_price);
                sumQty+=or_item.quantity;
            }

            int customer_id = (int) jObject.get("customer_id");
            CustomerAvg customerAvg = customer_totals.get(customer_id);
            if(customerAvg == null){
                customerAvg = new CustomerAvg(customer_id, sumQty, total_amount);
            }else{
                customerAvg.qty = customerAvg.qty + sumQty;
                customerAvg.total = customerAvg.total + total_amount;
            }
            customer_totals.put(customer_id, customerAvg);
            Double total_prev = map_seller.getOrDefault(seller.seller_id, 0.0);
            map_seller.put(seller.seller_id, total_amount + total_prev);
            double roundOff = Math.round(total_amount * 100.0) / 100.0;
            seller.total = roundOff;
            sellers.add(seller);
            detail.total = roundOff;
            order_details.add(detail);


        }
        /*
2) Parse JSON data.
You can use www.quicktype.io or any other tool of your preference to parse the data to a structured object.
3) For each seller, show the seller ID and the total amount sold by that seller. Selers should be listed in descending order by the total amount sold. Amounts should be formatted with 2 decimals.
4) Extract a chronologically ordered list with the days on which orders were created and the total value of the orders for the respective days. All dates are in UTC. The expected output format is:
Date in YYYY-MM-DD format, Amount
5) Display a list with the IDs of the sellers who sold more than $1000.
6) Display a list of all the order IDs in descending order by their total value.
7) Display a list of top 3 best performing product categories by the total value of products sold.
8) Display the average amount spent by a customer.
9) Create token based authentication
        * */
//Seller_id: 245; total: 464.91, Seller_id: 245; total: 299.97,
        // For each seller, show the seller ID and the total amount sold by that seller.
        // Selers should be listed in descending order by the total amount sold. Amounts should be formatted with 2 decimals.

        //System.out.println(order_details);
       // System.out.println("Answer 3: " + map_seller);
        List<Seller> sellers_sorted = new ArrayList<>();
        List<Integer> sellers_thousand = new ArrayList<>();
        for (Map.Entry<Integer, Double> entry : map_seller.entrySet()) {
            Seller seller = new Seller();
            seller.seller_id = entry.getKey();
            seller.total = Math.round(entry.getValue() * 100.0) / 100.0;
            sellers_sorted.add(seller);
            if(seller.total > 1000){
                sellers_thousand.add(seller.seller_id);
            }
        }
        sellers_sorted.sort((o1, o2) -> Integer.compare(o2.seller_id, o1.seller_id));
        System.out.println("Answer 3: " + sellers_sorted);
        // Display a list with the IDs of the sellers who sold more than $1000.
        System.out.println("Answer 4: " + sellers_thousand);

        //Display a list of all the order IDs in descending order by their total value.
        order_details.sort(Comparator.comparingDouble((OrderDetails o) -> o.total).reversed());

        System.out.println("Answer 5: " + order_details);
        //Display a list of top 3 best performing product categories by the total value of products sold.
        //System.out.println(product_category_qty);
        PriorityQueue<Product> minHeap = new PriorityQueue<>(Comparator.comparingInt(p -> p.quantity));
        for (Map.Entry<String, Integer> entry : product_category_qty.entrySet()){
            minHeap.offer(new Product(entry.getKey(), entry.getValue()));
            if (minHeap.size() > 3){
                minHeap.poll();
            }
        }
        System.out.println("Answer 6: " + minHeap);
        //Display the average amount spent by a customer.
        System.out.println("Answer 7: " + customer_totals);
        //save total and qty on a pojo by customer
        for(Map.Entry<Integer, CustomerAvg> entry : customer_totals.entrySet()){
            int customer_id = entry.getKey();
            CustomerAvg customerAvg = entry.getValue();
            System.out.println("customer_id: " + customer_id + ", Average amount spent: " + (customerAvg.total / customerAvg.qty));

        }

    }
}
