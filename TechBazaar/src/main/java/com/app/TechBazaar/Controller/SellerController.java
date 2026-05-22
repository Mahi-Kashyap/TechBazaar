package com.app.TechBazaar.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.app.TechBazaar.DTO.ProductDto;
import com.app.TechBazaar.Model.Feedback;
import com.app.TechBazaar.Model.Orders;
import com.app.TechBazaar.Model.Orders.OrderStatus;
import com.app.TechBazaar.Model.ProductCategory;
import com.app.TechBazaar.Model.Products;
import com.app.TechBazaar.Model.Users;
import com.app.TechBazaar.Repository.FeedbackRepository;
import com.app.TechBazaar.Repository.OrderRepository;
import com.app.TechBazaar.Repository.ProductCategoryRepository;
import com.app.TechBazaar.Repository.ProductRepository;
import com.app.TechBazaar.Repository.UserRepository;
import com.app.TechBazaar.Service.OrderService;
import com.app.TechBazaar.Service.ProductService;
import com.app.TechBazaar.Service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/Seller")
public class SellerController {
	
	@Autowired
	private HttpSession session;
	
	@Autowired
	private ProductService productService;
	
	@Autowired
	private ProductCategoryRepository productCategoryRepo;
	
	@Autowired
	private ProductRepository productRepo;
	
	@Autowired
	private UserRepository userRepo;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private OrderRepository orderRepo;
	
	@Autowired
	private OrderService orderService;
	
	@Autowired
	private FeedbackRepository feedbackRepo;
 
	@GetMapping("/Dashboard")
	public String ShowDashboard(Model model)
	{
		Users seller = (Users) session.getAttribute("loggedInSeller");
		if(session.getAttribute("loggedInSeller")==null)
		{
			return "redirect:/Login";
		}
		model.addAttribute("totalProducts", productRepo.countBySeller(seller));
		model.addAttribute("totalOrders", orderRepo.countBySeller(seller));
		model.addAttribute("completedOrders", orderRepo.countBySellerAndOrderStatus(seller, OrderStatus.DELIVERED));
		model.addAttribute("cancelledOrders", orderRepo.countBySellerAndOrderStatus(seller, OrderStatus.CANCELLED));
		
		List<Orders> recentOrders = orderRepo.findTop5BySellerOrderByOrderedAtDesc(seller);
		model.addAttribute("recentOrders", recentOrders);
		
		model.addAttribute("topProduct", orderRepo.getTopSellingProductBySeller(seller));
		
		Double monthlyRevenue = orderRepo.getCurrentMonthRevenueBySeller(seller);
		Double totalRevenue = orderRepo.getTotalRevenueBySeller(seller);
		Double inStockRevenue = productRepo.getTotalInStockRevenueBySeller(seller);
		
		if(monthlyRevenue == null){
		    monthlyRevenue = 0.0;
		}

		if(totalRevenue == null){
		    totalRevenue = 0.0;
		}

		if(inStockRevenue == null){
		    inStockRevenue = 0.0;
		}
		
		model.addAttribute("monthlyRevenue", monthlyRevenue);
		model.addAttribute("totalRevenue", totalRevenue);
		model.addAttribute("inStockRevenue", inStockRevenue);
		
		return "Seller/Dashboard";
	}
	
	
	

	@GetMapping("/AddProduct")
	public String ShowAddProduct(Model model)
	{
		if(session.getAttribute("loggedInSeller")==null)
		{
			return "redirect:/login";
		}
		List<ProductCategory> categories = productCategoryRepo.findAll();
		model.addAttribute("categories", categories);
		model.addAttribute("productDto", new ProductDto());
		return "Seller/AddProduct";
	}
	
	@PostMapping("/AddProduct")
	public String AddProduct(@ModelAttribute("productDto") ProductDto dto, @RequestParam("productMultiImages") MultipartFile[] productImages , RedirectAttributes attributes)
	{
		try {
			Users seller = (Users) session.getAttribute("loggedInSeller");
			productService.saveProduct(dto, productImages, seller);
			attributes.addFlashAttribute("msg", "Product successfully added");
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
		}
		return "redirect:/Seller/AddProduct";
	}
	
	@GetMapping("/ManageProduct")
	public String ShowManageProduct(Model model)
	{
		if(session.getAttribute("loggedInSeller")==null)
		{
			return "redirect:/login";
		}
		Users seller = (Users) session.getAttribute("loggedInSeller");
		List<Products> products = productRepo.findAllBySeller(seller);
		model.addAttribute("products", products);
		return "Seller/ManageProduct";
	}
	
	@GetMapping("/ProductVisibility/{id}")
	public String ProductVisibility(@PathVariable long id)
	{
		productService.ProductVisibility(id);
		return "redirect:/Seller/ManageProduct";
	}

	@GetMapping("/ManageOrders")
	public String ShowManageOrders(@RequestParam(value = "selectedStatus", required = false) OrderStatus orderStatus , Model model)
	{
		if(session.getAttribute("loggedInSeller")==null)
		{
			return "redirect:/login";
		}
		Users user = (Users) session.getAttribute("loggedInSeller");
	
		if (orderStatus!=null) {
			
			List<Orders> orders = orderRepo.findAllBySellerAndOrderStatus(user, orderStatus);
			model.addAttribute("orders", orders);
		}
		else
		{
			List<Orders> orders = orderRepo.findAllBySeller(user);
			model.addAttribute("orders", orders);
		}
		model.addAttribute("orderStatus", Orders.OrderStatus.values());
		return "Seller/ManageOrders";
	}
	
	@GetMapping("/UpdateOrderStatus/{id}")
	public String UpdateOrderStatus(@PathVariable("id") long id , RedirectAttributes attributes)
	{
		try {
		attributes.addFlashAttribute("msg", "Order successfully "+ orderService.updateOrderStatus(id));
		} catch (Exception e) {
			System.err.println(e.getMessage());
		}
		return "redirect:/Seller/ManageOrders";
	}
	@GetMapping("/CancelOrder/{id}")
	public String CancelOrder(@PathVariable("id") long id , RedirectAttributes attributes)
	{
		try {
			orderService.cancelOrder(id);
			attributes.addFlashAttribute("msg", "Order cancelled successfully");
			return "redirect:/Seller/ManageOrders";
		} catch (Exception e) {
		e.printStackTrace();
		attributes.addFlashAttribute("msg", e.getMessage());
		return "redirect:/Seller/ManageOrders";
		}
		
	}
	
	@GetMapping("/EditProfile")
	public String ShowEditProfile(Model model)
	{
		if(session.getAttribute("loggedInSeller")==null)
		{
			return "redirect:/login";
		}
		
		Users seller = (Users) session.getAttribute("loggedInSeller");
		model.addAttribute("dto", seller);
		return "Seller/EditProfile";
	}
	
	
	
	@PostMapping("/EditProfile")
	public String EditProfile(@ModelAttribute("dto") Users user , RedirectAttributes attributes)
	{
		try {
			userService.editProfile(user);
			attributes.addFlashAttribute("msg", "Edit Successfully");
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
		}
		return "redirect:/Login";
	}
	// Change Password
	
	@GetMapping("/ChangePassword")
	public String ShowChangePassword(RedirectAttributes attributes) {

		if (session.getAttribute("loggedInSeller") == null) {
			attributes.addFlashAttribute("msg", "Session Expired");
			return "redirect:/Login";
		}
		return "Seller/ChangePassword";

	}
	
	@PostMapping("/ChangePassword")
	public String ChangePassword(HttpServletRequest request, RedirectAttributes attributes) {
		try {
			String newPassword = request.getParameter("newPass");
			String oldPassword = request.getParameter("oldPass");
			String confirmPassword = request.getParameter("confirmPass");

			Users seller = (Users) session.getAttribute("loggedInSeller");
			userService.changePassword(seller, oldPassword, newPassword, confirmPassword);
			attributes.addFlashAttribute("msg", "Password Successfully changed");
			return "redirect:/Login";
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
			return "redirect:/Seller/ChangePassword";
		}
	}
	
	
	// Logout
	@GetMapping("/logout")
	public String Logout() {
		session.removeAttribute("loggedInSeller");
		return "redirect:/Login";
	}
	
	// Update profile pic
	
	@GetMapping("/UpdateProfilePic")
	public String ShowUpdateProfilePic()
	{
		if(session.getAttribute("loggedInSeller")==null)
		{
			return "redirect:/Login";
		}
		return "Seller/UpdateProfilePic";
	}

	@PostMapping("/UpdateProfilePic")
	public String UpdateProfilePic(@RequestParam("profilePic") MultipartFile profilePic , RedirectAttributes attributes)
	{
		try {
			Users seller = (Users) session.getAttribute("loggedInSeller");
			userService.updateProfilePic(seller, profilePic);
			attributes.addFlashAttribute("msg","Profile Pic successfully updated");
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
		}
		return "redirect:/Seller/UpdateProfilePic";
	}
	
	@GetMapping("/Feedback")
	public String ShowFeedback(Model model)
	{
		Users seller = (Users) session.getAttribute("loggedInSeller");
		List<Feedback> feedbacks = feedbackRepo.findAllBySeller(seller);
		model.addAttribute("feedbacks", feedbacks);
		if(session.getAttribute("loggedInSeller")==null)
		{
			return "redirect:/Login";
		}
		return "Seller/Feedback";
	}
	
	@GetMapping("/EditProduct")
	public String EditProduct(@RequestParam("id") long id, Model model)
	{
		Users seller = (Users) session.getAttribute("loggedInSeller");
	    if(seller==null){
	        return "redirect:/Login";
	    }
	    Products product= productService.getProductByIdAndSeller(id, seller);
	    
	    model.addAttribute("product", product);
	    model.addAttribute("categories", productCategoryRepo.findAll());
		return "Seller/EditProduct";
	}
	
	@PostMapping("/EditProduct")
	public String EditProduct(@ModelAttribute("product") Products product, @RequestParam("productMultiImages") MultipartFile[] productImages, RedirectAttributes attributes) {
		try {

	        Users seller = (Users) session.getAttribute("loggedInSeller");
	        if(seller == null){
	            return "redirect:/Login";
	        }
	        
	        productService.updateProduct(product, seller, productImages);
	        attributes.addFlashAttribute("msg", "Product updated successfully");

	    } catch (Exception e) {
	        attributes.addFlashAttribute("msg", e.getMessage());
	    }
		return "redirect:/Seller/ManageProducts";
	}
}
