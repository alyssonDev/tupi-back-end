package mobi.audax.base.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class PagbankPayloadInput {
	
	 private String id;
	 private String reference_id;
	 private String created_at;
	 private Shipping shipping;
	 private List< Object > items = new ArrayList<>();
	 private Customer customer;
	 private List < Charges > charges = new ArrayList <> ();
	 private List < Object > qr_code = new ArrayList <> ();
	 private List < Object > links = new ArrayList <> ();
	 
}
