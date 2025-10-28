package mobi.audax.base.dto;

import lombok.Data;

@Data
public class Summary {
	private long total;
    private long paid;
    private long refunded;
}
