package mobi.audax.base.dto;

import java.util.ArrayList;

import lombok.Data;

@Data
public class Customer {

	 private String name;
	 private String email;
	 private String tax_id;
	 ArrayList< Object > phones = new ArrayList < Object > ();


}
