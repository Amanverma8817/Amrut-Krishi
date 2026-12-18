package in.sp.main.api;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

import in.sp.main.entities.Orders;
import in.sp.main.services.OrderService;

@RestController
@RequestMapping("/api")
public class OrdersApi 
{
	@Autowired
	private OrderService OrderService;
	
	
//  @PostMapping("/storeOrderDetails")	
//  public ResponseEntity<String> storeUserOrdersDetails(@RequestBody Orders orders)
//  {
//	  OrderService.storeUserOrders(orders);
//	  return ResponseEntity.ok("Order detals stored successfully");
//  }
	
  @PostMapping("/storeOrderDetails")	
  public ResponseEntity<String> storeUserOrdersDetails(@RequestBody Orders orders) throws RazorpayException
  {
	  RazorpayClient razorpayClient = new RazorpayClient("rzp_test_K43SejdmPVheHC", "0gdsjz99HEyzuZOTpejZYT74");

	  JSONObject orderRequest = new JSONObject();
	  orderRequest.put("amount",orders.getCourseAmount());
	  orderRequest.put("currency","INR");
	  orderRequest.put("receipt", "rcpt_id_"+System.currentTimeMillis());
	  

	  Order order = razorpayClient.orders.create(orderRequest);
	  
	  System.out.println(order);
	  
	  String OrderId = (order.get("id"));
	  orders.setOrderId(OrderId);
	  
	  OrderService.storeUserOrders(orders);
	  return ResponseEntity.ok("Order detals stored successfully");
  }
	
}
