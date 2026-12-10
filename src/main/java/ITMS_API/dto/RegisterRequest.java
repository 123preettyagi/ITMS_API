package ITMS_API.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegisterRequest 
{
	
	 @NotBlank(message = "Email is required")
	 @Pattern(
			    regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
			    message = "Please enter a valid email format"
			)
	  @Email(message = "Please enter a valid email address")
    private String email;
	 
	 @NotBlank(message = "Password is required")
	    @Size(min = 8, max = 20,
	          message = "Password must be between 8 and 20 characters")
	    @Pattern(
	        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).+$",
	        message = "Password must contain at least one uppercase letter, one lowercase letter, one number and one special character"
	    )
    private String password;
	 
	 @NotBlank(message = "Role is required")
	    @Pattern(
	        regexp = "^(ADMIN|USER)$",
	        message = "Role must be either ADMIN or USER"
	    )
    private String role;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    
	public String getRole() {
		return role;
	}
	public void setRole(String role) {
		this.role = role;
	}
    
    
}