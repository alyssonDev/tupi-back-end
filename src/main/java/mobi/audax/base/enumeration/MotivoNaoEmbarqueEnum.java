package mobi.audax.base.enumeration;

public enum MotivoNaoEmbarqueEnum {
	MT("MT");

	private final String name;

	private MotivoNaoEmbarqueEnum(String name) {
		this.name = name;
	}

	public String getName() {
		return name;
	}
}
