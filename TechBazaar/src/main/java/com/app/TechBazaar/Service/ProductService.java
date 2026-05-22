package com.app.TechBazaar.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.app.TechBazaar.DTO.ProductDto;
import com.app.TechBazaar.Model.Products;
import com.app.TechBazaar.Model.Products.ProductStatus;
import com.app.TechBazaar.Model.Users;
import com.app.TechBazaar.Repository.ProductCategoryRepository;
import com.app.TechBazaar.Repository.ProductRepository;

@Service
public class ProductService {

	@Autowired
	private ProductRepository productRepo;
	
	@Autowired
	private ProductCategoryRepository productCategoryRepo;
	
	public void saveProduct(ProductDto productDto, MultipartFile[] images, Users user)
	{
		try {
			if(images.length<1)
			{
				throw new RuntimeException("Atleast upload one image");
			}
			if(images.length>5)
			{
				throw new RuntimeException("You can upload maximum five images");
			}
			
			if(productDto.getQuantityAvailable()<3)
			{
				throw new RuntimeException("Low available quantity you can't list your product");
			}
			String uploadDir = "public/ProductImages/";
			File folder = new File(uploadDir);
			if(!folder.exists())
			{
				folder.mkdirs();
			}
			List<String> productImagesNames = new ArrayList<>();
			for(MultipartFile image : images)
			{
				String storageFileName = UUID.randomUUID()+"_"+image.getOriginalFilename();
				Path uploadPath = Paths.get(uploadDir, storageFileName);
				Files.copy(image.getInputStream(), uploadPath, StandardCopyOption.REPLACE_EXISTING);
				productImagesNames.add(storageFileName);
			}
			//save product into model
			Products product = new Products();
			product.setProductName(productDto.getProductName());
			product.setProductDescription(productDto.getProductDescription());
			product.setBrandName(productDto.getBrandName());
			product.setPricePerUnit(productDto.getPricePerUnit());
			product.setDiscount(productDto.getDiscount());
			product.setFinalPrice(productDto.getFinalPrice());
			product.setQuantityAvailable(productDto.getQuantityAvailable());
			product.setVisibility(true);
			
			
			product.setCategory(productDto.getCategory());
			
			product.setCancellationAllowed(productDto.isCancellationAllowed());
			product.setCodAvailable(productDto.isCodAvailable());
			product.setShippingType(productDto.getShippingType());
			product.setShippingCharge(productDto.getShippingCharge());
			product.setMinDeliveryDays(productDto.getMinDeliveryDays());
			product.setMaxDeliveryDays(productDto.getMaxDeliveryDays());
			product.setReturnAvailable(productDto.isReturnAvailable());
			product.setReturnConditions(productDto.getReturnCondition());
			product.setReturnDays(productDto.getReturnDays());
			product.setWarranty(productDto.isWarranty());
			product.setWarrantyDuration(productDto.getWarrantyDuration());
			product.setWarrantyTerms(productDto.getWarrantyTerms());
			product.setWarrantyUnit(productDto.getWarrantyUnit());
			product.setStatus(ProductStatus.AVAILABLE);
			product.setCreatedAt(LocalDateTime.now());
			product.setUpdatedAt(LocalDateTime.now());
			product.setSeller(user);
			product.setProductImages(productImagesNames);
			
			productRepo.save(product);
			
		} catch (Exception e) {
			throw new RuntimeException(e.getMessage());
		}
	}
	
	public void ProductVisibility(long id )
	{
		Products product = productRepo.findById(id).orElseThrow(()-> new RuntimeException("Product not found"));
		if(product.isVisibility())
		{
			product.setVisibility(false);
		}
		else
		{
			product.setVisibility(true);
		}
		productRepo.save(product);
	}
	public void setProductVisibility(Users user , boolean visibility)
	{
		List<Products> products = productRepo.findAllBySeller(user);
		for(Products product : products)
		{
			product.setVisibility(visibility);
			productRepo.save(product);
		}
	}
	public Products getProductByIdAndSeller(long id , Users user)
	{
		return productRepo.findByIdAndSeller(id, user);
	}
	
	public void updateProduct(Products products, Users user , MultipartFile[] productsImage) throws IOException
	{
		try {
			Products existingProduct = productRepo.findByIdAndSeller(products.getId(), user);
			if(existingProduct == null)
			{
				throw new RuntimeException("Product Not found");
			}
			
			existingProduct.setProductName(products.getProductName());
			existingProduct.setProductDescription(products.getProductDescription());
			existingProduct.setBrandName(products.getBrandName());
			existingProduct.setPricePerUnit(products.getPricePerUnit());
			existingProduct.setDiscount(products.getDiscount());
			existingProduct.setFinalPrice(products.getFinalPrice());
			existingProduct.setQuantityAvailable(products.getQuantityAvailable());
			existingProduct.setVisibility(true);
			
			existingProduct.setCancellationAllowed(products.isCancellationAllowed());
			existingProduct.setCodAvailable(products.isCodAvailable());
			existingProduct.setReturnAvailable(products.isReturnAvailable());
			existingProduct.setReturnDays(products.getReturnDays());
			existingProduct.setReturnConditions(products.getReturnConditions());
			
			existingProduct.setWarranty(products.isWarranty());
			existingProduct.setWarrantyDuration(products.getWarrantyDuration());
			existingProduct.setWarrantyTerms(products.getWarrantyTerms());
			existingProduct.setWarrantyUnit(products.getWarrantyUnit());
			
			
			existingProduct.setShippingType(products.getShippingType());
			existingProduct.setShippingCharge(products.getShippingCharge());
			existingProduct.setMinDeliveryDays(products.getMinDeliveryDays());
			existingProduct.setMaxDeliveryDays(products.getMaxDeliveryDays());
			
			int qty = products.getQuantityAvailable();
			existingProduct.setQuantityAvailable(qty);
			if(qty <= 0)
			{
				existingProduct.setStatus(ProductStatus.OUT_OF_STOCK);
			}
			else
			{
				existingProduct.setStatus(ProductStatus.AVAILABLE);
			}
			
			existingProduct.setUpdatedAt(LocalDateTime.now());
			if(productsImage != null && productsImage.length > 0 && !productsImage[0].isEmpty())
			{
				if(productsImage.length>5)
				{
					throw new  RuntimeException("You can upload max 5 images");
				}
				String uploadDir = "public/ProductImages/";
				File folder = new File(uploadDir);
				if (!folder.exists()) {
					folder.mkdirs();
				}
				
				List<String> newImagesNames = new ArrayList<String>();
				for(MultipartFile image : productsImage)
				{
					String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
					Path path = Paths.get(uploadDir, fileName);
					Files.copy(image.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
					newImagesNames.add(fileName);
				}
				existingProduct.setProductImages(newImagesNames);
			}
			productRepo.save(existingProduct);
		} catch (Exception e) {
			throw new RuntimeException("Error updating product: "+ e.getMessage());
		}
	}
}














