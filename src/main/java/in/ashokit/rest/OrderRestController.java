package in.ashokit.rest;

import in.ashokit.dto.ApiResponse;
import in.ashokit.dto.OrderDto;
import in.ashokit.dto.PurchaseOrderRequestDto;
import in.ashokit.dto.PurchaseOrderResponseDto;
import in.ashokit.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/order")
@CrossOrigin
public class OrderRestController {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private OrderService orderService;

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<PurchaseOrderResponseDto>> createOrder(@RequestBody PurchaseOrderRequestDto purchaseOrder) throws Exception{

        PurchaseOrderResponseDto orderResponseDto = orderService.createOrder(purchaseOrder);

        ApiResponse<PurchaseOrderResponseDto> response = new ApiResponse<>();
        if (orderResponseDto != null) {
            response.setStatusCode(201);
            response.setMessage("Order Placed Successfully");
            response.setData(orderResponseDto);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } else {
            response.setStatusCode(500);
            response.setMessage("Failed to create Order");
            response.setData(null);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/update/{orderId}")
    public ResponseEntity<ApiResponse<OrderDto>> updateOrder(@PathVariable Integer orderId, @RequestBody OrderDto orderDto){

        OrderDto updatedOrder = orderService.updateOrder(orderId, orderDto);

        // calling Notifications Microservice
        ParameterizedTypeReference<ApiResponse<String>> typeReference = new ParameterizedTypeReference<ApiResponse<String>>() {};
        ResponseEntity<ApiResponse<String>> re = restTemplate.exchange("http://NOTIFICATIONS-API/api/notification/order-confirmation/"+orderId, HttpMethod.POST, null, typeReference);
        String msg = re.getBody().getMessage();

        ApiResponse<OrderDto> response = new ApiResponse<>();
        if (updatedOrder != null) {
            response.setStatusCode(200);
            response.setMessage("Order Updated Successfully, " + msg);
            response.setData(updatedOrder);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } else {
            response.setStatusCode(500);
            response.setMessage("Failed to update Order");
            response.setData(updatedOrder);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    @PutMapping("/cancel/{orderId}")
    public ResponseEntity<ApiResponse<OrderDto>> cancelOrder(@PathVariable Integer orderId) throws Exception{

        OrderDto cancelledOrder = orderService.cancelOrder(orderId);

        // calling Notifications Microservice
        ParameterizedTypeReference<ApiResponse<String>> typeReference = new ParameterizedTypeReference<ApiResponse<String>>() {};
        ResponseEntity<ApiResponse<String>> re = restTemplate.exchange("http://NOTIFICATIONS-API/api/notification/cancel-order-notification/"+orderId, HttpMethod.POST, null, typeReference);
        String msg = re.getBody().getMessage();

        ApiResponse<OrderDto> response = new ApiResponse<>();
        if (cancelledOrder != null) {
            response.setStatusCode(200);
            response.setMessage("Order Cancelled Successfully, " + msg);
            response.setData(cancelledOrder);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } else {
            response.setStatusCode(500);
            response.setMessage("Failed to cancel Order");
            response.setData(cancelledOrder);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/track/{trackingNumber}")
    public ResponseEntity<ApiResponse<OrderDto>> trackOrder(@PathVariable String trackingNumber) throws Exception{

        OrderDto order = orderService.trackOrder(trackingNumber);

        ApiResponse<OrderDto> response = new ApiResponse<>();
        if (order != null) {
            response.setStatusCode(200);
            response.setMessage("Order fetched Successfully");
            response.setData(order);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } else {
            response.setStatusCode(500);
            response.setMessage("Failed to fetch Order");
            response.setData(order);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/customer/{email}")
    public ResponseEntity<ApiResponse<List<OrderDto>>> getCustomerOrders(@PathVariable String email){
        ApiResponse<List<OrderDto>> response = new ApiResponse<>();

        List<OrderDto> customerOrders = orderService.getCustomerOrders(email);

        if(!customerOrders.isEmpty()){
            response.setStatusCode(200);
            response.setMessage("Orders fetched successfully");
            response.setData(customerOrders);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }else{
            response.setStatusCode(200);
            response.setMessage("No Orders Found");
            response.setData(Collections.emptyList());
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
    }


}
