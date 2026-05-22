package com.app.TechBazaar.DTO;

import org.springframework.web.multipart.MultipartFile;

public class FeedbackDTO {

	private int rating;
	
	private String message;
	
	private MultipartFile pic;
	
	
	
	public int getRating() {
		return rating;
	}
	public void setRating(int rating) {
		this.rating = rating;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
	public MultipartFile getPic() {
		return pic;
	}
	public void setPic(MultipartFile pic) {
		this.pic = pic;
	}
	
	
}
