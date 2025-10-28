package mobi.audax.base.util.helper;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Keys {

	private Object label;
	private Object key;
	private Object value;

	public Keys(Object key, Object value) {
		this.label = key;
		this.key = key;
		this.value = value;
	}

}
