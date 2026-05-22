package com.app.TechBazaar.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.app.TechBazaar.API.SendEmailService;
import com.app.TechBazaar.DTO.UserDTO;
import com.app.TechBazaar.Model.Products;
import com.app.TechBazaar.Model.Users;
import com.app.TechBazaar.Model.Users.LoginStatus;
import com.app.TechBazaar.Model.Users.UserRole;
import com.app.TechBazaar.Model.Users.UserStatus;
import com.app.TechBazaar.Repository.ProductRepository;
import com.app.TechBazaar.Repository.UserRepository;

@Service
public class UserService {

	@Autowired
	private UserRepository userRepo;
	
	@Autowired
	private SendEmailService emailService;
	
	
	@Autowired
	private ProductService productService;
	
	public String generateOTP()
	{
		return String.valueOf(100000 + new Random().nextInt(900000));
	}
	
	public void saveUserBuyer(UserDTO dto)
	{
		try {
			Users buyer = new Users();
			
			//Data from DTO
			buyer.setName(dto.getName());
			buyer.setContactNo(dto.getContactNo());
			buyer.setEmail(dto.getEmail());
			buyer.setPassword(dto.getPassword());
			buyer.setGender(dto.getGender());
			
			//Manual Data
			buyer.setLoginstatus(LoginStatus.INACTIVE);
			buyer.setRole(UserRole.BUYER);
			buyer.setUserStatus(UserStatus.UNBLOCKED);
			buyer.setRegDate(LocalDateTime.now());
			
			// OTP verification
			String otp = generateOTP();
			buyer.setOtp(otp);
			buyer.setExpiryTime(LocalDateTime.now().plusMinutes(5));
			buyer.setVerified(false);
			
			emailService.sendRegistrationOTP(buyer, otp);
			userRepo.save(buyer);
			
			System.err.println(otp +"OTP for email "+buyer.getEmail());
		} catch (Exception e) {
			System.err.println("Error from service : "+e.getMessage());
			throw new RuntimeException("Something went wrong , Please try again");
		}
	}
	
	public void saveUserSeller(UserDTO dto)
	{
		try {
			
			//DAta from dto
			Users seller = new Users();
			seller.setName(dto.getName());
			seller.setContactNo(dto.getContactNo());
			seller.setEmail(dto.getEmail());
			seller.setPassword(dto.getPassword());
			seller.setGender(dto.getGender());
			seller.setAadharNo(dto.getAadharNo());
			seller.setPanCard(dto.getPanCard());
			seller.setGstno(dto.getGstno());
			seller.setAddress(dto.getAddress());
			
			//Manual data
			seller.setLoginstatus(LoginStatus.INACTIVE);
			seller.setRole(UserRole.SELLER);
			seller.setUserStatus(UserStatus.UNBLOCKED);
			seller.setRegDate(LocalDateTime.now());
			
			// OTP Verification
			String otp = generateOTP();
			seller.setOtp(otp);
			seller.setExpiryTime(LocalDateTime.now().plusMinutes(5));
			seller.setVerified(false);
			
			emailService.sendRegistrationOTP(seller, otp);
			userRepo.save(seller);
			System.err.println(otp +"OTP for email " +seller.getEmail());
			
		} catch (Exception e) {
			System.err.println("Error from Service : "+e.getMessage());
			throw new RuntimeException("Something went wrong , Please try again");
		}
	}
	
	
	
	public boolean verifyOTP(String email, String otp) throws Exception
	{
		Users user = userRepo.findByEmail(email);
		if(user.getOtp().equals(otp) && LocalDateTime.now().isBefore(user.getExpiryTime()))
		{
			user.setVerified(true);
			emailService.sendRegistrationSuccessEmail(user, user.getPassword());
			userRepo.save(user);
			return true;
			
		}
		return false;
	}
	
	public void ResendOTP(String email)
	{
		String otp = generateOTP();
		Users user = userRepo.findByEmail(email);
		user.setExpiryTime(LocalDateTime.now().plusMinutes(5));
		user.setOtp(otp);
		System.err.println("New Resend OTP : "+otp);
		emailService.sendRegistrationOTP(user, otp);
		userRepo.save(user);
	}
	
	public void changePassword(Users user , String oldPass, String newPass, String confirmPass)
	{
		try {
			if(!newPass.equals(confirmPass))
			{
				throw new RuntimeException("New Password and Confirm Password are not same");
			}
			
			if(newPass.equals(user.getPassword()))
			{
				throw new RuntimeException("New Password can not be same as old Password");
			}
			
			if(!oldPass.equals(user.getPassword()))
			{
				throw new RuntimeException("Invalid Old Password");
			}
			
			user.setPassword(confirmPass);
			userRepo.save(user);
			
		} catch (Exception e) {
			throw new RuntimeException(e.getMessage());
		}
	}
	
	public void updateUserStatus(long id)
	{
		Users user = userRepo.findById(id).orElseThrow(()-> new RuntimeException("User not found"));
		if(user.getUserStatus().equals(UserStatus.BLOCKED))
		{
			user.setUserStatus(UserStatus.UNBLOCKED);
			// update product
			if(user.getRole().equals(UserRole.SELLER))
			{
				productService.setProductVisibility(user, true);
			}
		}
		else if(user.getUserStatus().equals(UserStatus.UNBLOCKED))
		{
			user.setUserStatus(UserStatus.BLOCKED);
			//update product
			if(user.getRole().equals(UserRole.SELLER))
			{
				productService.setProductVisibility(user, false);
			}
		}
		userRepo.save(user);
	}
	
	public void deleteUser(long id)
	{
		Users user = userRepo.findById(id).orElseThrow(()-> new RuntimeException("User not found"));
		if(user.getRole().equals(UserRole.SELLER))
		{
			user.setUserStatus(UserStatus.DELETED);
			//Deactivate product also
			productService.setProductVisibility(user, false);
		}
		else
		{
			user.setUserStatus(UserStatus.DELETED);
		}
		userRepo.save(user);
	}
	
	public void updateProfilePic(Users user , MultipartFile profilePic) throws IOException
	{
		String storageFileName = UUID.randomUUID()+"_"+profilePic.getOriginalFilename();
		String uploadDir ="public/ProfilePic/";
		Path uploadPath = Paths.get(uploadDir);
		
		if(!Files.exists(uploadPath))
		{
			Files.createDirectories(uploadPath);
		}
		if(Paths.get(uploadDir+user.getProfilePic())!=null)
		{
			Files.deleteIfExists(Paths.get(uploadDir+user.getProfilePic()));
		}
		Files.copy(profilePic.getInputStream(),Paths.get(uploadDir+storageFileName), StandardCopyOption.REPLACE_EXISTING);
		user.setProfilePic(storageFileName);
		userRepo.save(user);
	}
	
	public void editProfile(Users seller)
	{
		Users existingProfile = userRepo.findById(seller.getId()).orElseThrow(null);
		existingProfile.setName(seller.getName());
		existingProfile.setEmail(seller.getEmail());
		existingProfile.setContactNo(seller.getContactNo());
		existingProfile.setGender(seller.getGender());
		existingProfile.setAadharNo(seller.getAadharNo());
		existingProfile.setPanCard(seller.getPanCard());
		existingProfile.setGstno(seller.getGstno());
		existingProfile.setAddress(seller.getAddress());
		
		userRepo.save(existingProfile);
	}
}
