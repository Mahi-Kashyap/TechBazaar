package com.app.TechBazaar.Controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

import com.app.TechBazaar.DTO.ProductCategoryDto;
import com.app.TechBazaar.Model.Enquiry;
import com.app.TechBazaar.Model.Feedback;
import com.app.TechBazaar.Model.Orders;
import com.app.TechBazaar.Model.Orders.OrderStatus;
import com.app.TechBazaar.Model.ProductCategory;
import com.app.TechBazaar.Model.Users;
import com.app.TechBazaar.Model.Users.UserRole;
import com.app.TechBazaar.Model.Users.UserStatus;
import com.app.TechBazaar.Repository.EnquiryRepository;
import com.app.TechBazaar.Repository.FeedbackRepository;
import com.app.TechBazaar.Repository.OrderRepository;
import com.app.TechBazaar.Repository.ProductCategoryRepository;
import com.app.TechBazaar.Repository.ProductRepository;
import com.app.TechBazaar.Repository.UserRepository;
import com.app.TechBazaar.Service.ProductCategoryService;
import com.app.TechBazaar.Service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/Admin")
public class AdminController {

	@Autowired
	private HttpSession session;

	@Autowired
	private UserRepository userRepo;

	@Autowired
	private UserService userService;

	@Autowired
	private ProductCategoryRepository productCategoryRepo;

	@Autowired
	private ProductCategoryService productCategoryService;
	
	@Autowired
	private OrderRepository orderRepo;
	
	@Autowired
	private ProductRepository productRepo;
	
	@Autowired
	private EnquiryRepository enquiryRepo;
	
	@Autowired
	private FeedbackRepository feedbackRepo;

	@GetMapping("/Dashboard")
	public String ShowDshboard(Model model) {
		if (session.getAttribute("loggedInAdmin") == null) {
			return "redirect:/Login";
		}
		model.addAttribute("sellerCount", userRepo.countByRoleAndUserStatusNot(UserRole.SELLER, UserStatus.DELETED));
		model.addAttribute("buyerCount", userRepo.countByRoleAndUserStatusNot(UserRole.BUYER, UserStatus.DELETED));
		model.addAttribute("productCount",productRepo.count());
		model.addAttribute("orderCount", orderRepo.count());
		model.addAttribute("categoryCount", productCategoryRepo.count());
		model.addAttribute("enquiryCount", enquiryRepo.count());
		model.addAttribute("cancelledOrders", orderRepo.countByOrderStatus(OrderStatus.CANCELLED));
		model.addAttribute("confirmedOrders", orderRepo.countByOrderStatus(OrderStatus.CONFIRMED));
		model.addAttribute("deliveredOrders", orderRepo.countByOrderStatus(OrderStatus.DELIVERED));
		
		// monthly order stats for chart
				List<Object[]> stats = orderRepo.getMonthlyOrderStatus();

				Map<Integer, Long> monthCountMap = new HashMap<>();

				for (Object[] row : stats) {
					int monthNumber = ((Integer) row[0]).intValue();
					long count = ((Long) row[1]).longValue();
					monthCountMap.put(monthNumber, count);

				}

				List<String> orderMonths = new ArrayList<String>();
				List<Long> orderCounts = new ArrayList<Long>();

				String monthNames[] = { "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec" };

				for (int i = 1; i <= monthNames.length; i++) {
					orderMonths.add(monthNames[i - 1]);
					orderCounts.add(monthCountMap.getOrDefault(i, 0L));

				}
				model.addAttribute("orderMonths", orderMonths);
				model.addAttribute("orderCounts", orderCounts);

		
		
		
		List<Enquiry> recentEnquiries = enquiryRepo.findTop5ByOrderByEnquiryDateDesc();
		model.addAttribute("recentEnquiries", recentEnquiries);
		
		return "Admin/Dashboard";
	}

	@GetMapping("/ManageSellers")
	public String ShowManageSellers(Model model) {

		List<Users> sellers = userRepo.findAllByRoleAndIsVerifiedAndUserStatusNot(UserRole.SELLER, true,
				UserStatus.DELETED);
		model.addAttribute("sellers", sellers);
		if (session.getAttribute("loggedInAdmin") == null) {
			return "redirect:/Login";
		}
		return "Admin/ManageSellers";
	}

	@GetMapping("/UpdateUserStatus/{id}")
	public String UpdateUserStatus(@PathVariable long id , RedirectAttributes attributes,HttpServletRequest request)
	{
		try {
			userService.updateUserStatus(id);
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
		}
		String referer = request.getHeader("Referer");
		return "redirect:"+referer;
	}
	
	@GetMapping("/DeleteUser/{id}")
	public String DeleteUser(@PathVariable long id,HttpServletRequest request ,RedirectAttributes attributes)
	{
		try {
			userService.deleteUser(id);	
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
		}
		String referer = request.getHeader("Referer");
		return "redirect:"+referer;
	}
	
	@GetMapping("/ManageUsers")

	public String ShowManageUsers(Model model) {
		
		List<Users> users = userRepo.findAllByRoleAndIsVerifiedAndUserStatusNot(UserRole.BUYER, true, UserStatus.DELETED);
		model.addAttribute("users", users);
		if (session.getAttribute("loggedInAdmin") == null) {
			return "redirect:/Login";
		}
		return "Admin/ManageUsers";
	}

	@GetMapping("/ViewOrder")
	public String ShowViewOrder(Model model) {
		if (session.getAttribute("loggedInAdmin") == null) {
			return "redirect:/Login";
		}
		List<Orders> orders = orderRepo.findAll();
		model.addAttribute("orders", orders.reversed());
		return "Admin/ViewOrder";
	}

	@GetMapping("/AddCategory")
	public String ShowAddCategory(Model model) {
		if (session.getAttribute("loggedInAdmin") == null) {
			return "redirect:/Login";
		}

		model.addAttribute("dto", new ProductCategoryDto());
		List<ProductCategory> categories = productCategoryRepo.findAll();
		model.addAttribute("categories", categories);
	
		return "Admin/AddCategory";
	}

	@PostMapping("/AddCategory")
	public String AddCategory(@ModelAttribute("dto") ProductCategoryDto dto, RedirectAttributes attributes) {

		try {
			productCategoryService.saveProductCategory(dto);
			attributes.addFlashAttribute("msg", dto.getCategoryName() + "Category Successfully saved");
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
		}
		return "redirect:/Admin/AddCategory";
	}

	@GetMapping("/CategoryStatus/{id}")
	public String CategoryStatus(@PathVariable long id)
	{
		productCategoryService.updateCategoryStatus(id);
		return "redirect:/Admin/AddCategory";
		
	}
	
	@GetMapping("/Enquiry")
	public String ShowEnquiry(Model model) {
		List<Enquiry> enquiry = enquiryRepo.findAll();
		model.addAttribute("enquiry", enquiry);
		if (session.getAttribute("loggedInAdmin") == null) {
			return "redirect:/Login";
		}
		return "Admin/Enquiry";
	}

	@GetMapping("/Feedbacks")
	public String ShowFeedbacks(Model model) {
		List<Feedback> feedback = feedbackRepo.findAll();
		model.addAttribute("feedbacks", feedback);
		if (session.getAttribute("loggedInAdmin") == null) {
			return "redirect:/Login";
		}
		return "Admin/Feedbacks";
	}
		
	@GetMapping("/FeedbackStatus/{id}")
	public String FeedbackStatus(@PathVariable long id , RedirectAttributes attributes, HttpServletRequest request)
	{
		try {
			Feedback feedback = feedbackRepo.findById(id).orElseThrow(()-> new RuntimeException("Feedback not found"));
			
			if(feedback.isActive())
			{
				feedback.setActive(false);
			}
			else
			{
				feedback.setActive(true);
			}
			feedbackRepo.save(feedback);
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
		}
		String referer = request.getHeader("Referer");
		return "redirect:"+referer;
		
	}
	
	@GetMapping("/UpdateProfilePic")
	public String ShowUpdateProfilePic()
	{
		if(session.getAttribute("loggedInAdmin")==null)
		{
			return "redirect:/Login";
		}
		return "Admin/UpdateProfilePic";
	}

	@PostMapping("/UpdateProfilePic")
	public String UpdateProfilePic(@RequestParam("profilePic") MultipartFile profilePic , RedirectAttributes attributes)
	{
		try {
			Users admin = (Users) session.getAttribute("loggedInAdmin");
			userService.updateProfilePic(admin, profilePic);
			attributes.addFlashAttribute("msg","Profile Pic successfully updated");
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
		}
		return "redirect:/Admin/UpdateProfilePic";
	}
	
	@GetMapping("/ChangePassword")
	public String ShowChangePassword(RedirectAttributes attributes) {

		if (session.getAttribute("loggedInAdmin") == null) {
			attributes.addFlashAttribute("msg", "Session Expired");
			return "redirect:/Login";
		}
		return "Admin/ChangePassword";

	}

	@PostMapping("/ChangePassword")
	public String ChangePassword(HttpServletRequest request, RedirectAttributes attributes) {
		try {
			String newPassword = request.getParameter("newPass");
			String oldPassword = request.getParameter("oldPass");
			String confirmPassword = request.getParameter("confirmPass");

			Users admin = (Users) session.getAttribute("loggedInAdmin");
			userService.changePassword(admin, oldPassword, newPassword, confirmPassword);
			attributes.addFlashAttribute("msg", "Password Successfully changed");
			return "redirect:/Login";
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
			return "redirect:/Admin/ChangePassword";
		}
	}

	// Logout
	@GetMapping("/logout")
	public String Logout() {
		session.removeAttribute("loggedInAdmin");
		return "redirect:/Login";
	}
}
