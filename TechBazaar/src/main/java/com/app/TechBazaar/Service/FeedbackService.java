package com.app.TechBazaar.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.app.TechBazaar.DTO.FeedbackDTO;
import com.app.TechBazaar.Model.Feedback;
import com.app.TechBazaar.Model.Orders;
import com.app.TechBazaar.Model.Products;
import com.app.TechBazaar.Repository.FeedbackRepository;
import com.app.TechBazaar.Repository.OrderRepository;
import com.app.TechBazaar.Repository.ProductRepository;

@Service
public class FeedbackService {

	@Autowired
	private FeedbackRepository feedbackRepo;
	
	@Autowired
	private ProductRepository productRepo;
	
	@Autowired
	private OrderRepository orderRepo;
	
	private final String uploadDir = "public/feedback/";
	
	public void saveFeedback(FeedbackDTO dto ,long  orderId) throws IOException
	{
		Feedback feedback = new Feedback();
		
		Orders order = orderRepo.findById(orderId).orElseThrow(()-> new RuntimeException("Order not found"));
		
		Products product = order.getProduct();
		
		String imageName = null;
		
		//======Image upload====
		if(dto.getPic()!=null && !dto.getPic().isEmpty())
		{
			imageName = UUID.randomUUID() + "_" + dto.getPic().getOriginalFilename();
			Path uploadPath = Paths.get(uploadDir);
			if(!Files.exists(uploadPath))
			{
				Files.createDirectories(uploadPath);
			}
			try(InputStream is = dto.getPic().getInputStream())
			{
				Files.copy(is, uploadPath.resolve(imageName), StandardCopyOption.REPLACE_EXISTING);
			}
		}
		
		
		feedback.setRating(dto.getRating());
		feedback.setMessage(dto.getMessage());
		feedback.setSubmittedAt(LocalDateTime.now());
		feedback.setActive(true);
		feedback.setImage(imageName);
		feedback.setProduct(product);
		feedback.setUser(order.getUser());
		feedback.setSeller(product.getSeller());
		feedback.setOrder(order);
		
		feedbackRepo.save(feedback);
	}
}
