package com.app.TechBazaar.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.app.TechBazaar.DTO.SavedAddressDto;
import com.app.TechBazaar.Model.SavedAddress;
import com.app.TechBazaar.Model.Users;
import com.app.TechBazaar.Repository.SavedAddressRepository;
import com.app.TechBazaar.Service.SavedAddressService;
import com.app.TechBazaar.Service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/User")
public class UserController {

	@Autowired
	private HttpSession session;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private SavedAddressService savedAddressService;
	
	@Autowired
	private SavedAddressRepository savedAddressRepo;
	
	@GetMapping("/")
	public String ShowDashboard()
	{
		if(session.getAttribute("loggedInUser")==null)
		{
			return "redirect:Login";
		}
		return "index";
	}
	
	@GetMapping("/Profile")
	public String UserProfile()
	{
		return "User/Profile";
	}
	
	@GetMapping("/ChangePassword")
	public String ShowChangePassword(RedirectAttributes attributes)
	{
		if(session.getAttribute("loggedInUser")==null)
		{
			attributes.addFlashAttribute("msg", "session expired");
			return "redirect:/Login";
		}
		return "User/ChangePassword";
	}
	
	@PostMapping("/ChangePassword")
	public String ChangePassword(HttpServletRequest request, RedirectAttributes attributes) {
		try {
			String newPassword = request.getParameter("newPass");
			String oldPassword = request.getParameter("oldPass");
			String confirmPassword = request.getParameter("confirmPass");

			Users user = (Users) session.getAttribute("loggedInUser");
			userService.changePassword(user, oldPassword, newPassword, confirmPassword);
			attributes.addFlashAttribute("msg", "Password Successfully changed");
			return "redirect:/Login";
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
			return "redirect:/User/ChangePassword";
		}
	}
	
	@GetMapping("/ManageAddress")
	public String ShowManageAddress(Model model)	
	{
		Users user = (Users) session.getAttribute("loggedInUser");
		
		if(session.getAttribute("loggedInUser")==null)
		{	
			return "redirect:/Login";
		}
		SavedAddressDto dto = new SavedAddressDto();
		model.addAttribute("dto", dto);
		List<SavedAddress> savedAddresses = savedAddressRepo.findByUser(user);
		model.addAttribute("savedAddresses", savedAddresses);
		return "User/ManageAddress";
	}
	
	@PostMapping("/ManageAddress")
	public String ManageAddress(@ModelAttribute("dto") SavedAddressDto dto , RedirectAttributes attributes)
	{
		try {
			Users user = (Users) session.getAttribute("loggedInUser");
			savedAddressService.saveNewAddress(dto, user);
		} catch (Exception e) {
			System.err.println(e.getMessage());
		}
		return "redirect:/User/ManageAddress";
	}
	
	@GetMapping("/logout")
	public String Logout()
	{
		session.invalidate();
		return "redirect:/Login";
	}
	
	@PostMapping("/EditAddress")
	public String EditAddress(@RequestParam("id") long id , SavedAddressDto dto, RedirectAttributes attributes)
	{
		Users user = (Users) session.getAttribute("loggedInUser");
		try {
			savedAddressService.editAddress(dto, user, id);
			attributes.addFlashAttribute("msg", "Address Updated Successfully");
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
		}
		return "redirect:/User/ManageAddress";
	}
	
	@GetMapping("/DeleteAddress")
	public String DeleteAddress(@RequestParam("id") long id, RedirectAttributes attributes)
	{
		try {
			savedAddressRepo.deleteById(id);
			attributes.addFlashAttribute("msg", "Address delete Successfully");
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
		}
		return "redirect:/User/ManageAddress";
	}
}
