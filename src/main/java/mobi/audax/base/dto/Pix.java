package mobi.audax.base.dto;

import lombok.Data;

@Data
public class Pix {
	private String notification_id;
    private String end_to_end_id;
    private Holder holder;
}
