package GoApp.ListingCore;

import java.util.Collection;

public class MultipleErrorsException extends Exception {
	
	private static final long serialVersionUID = -3731873026773194045L;
	Collection<Throwable> throwables;

	public MultipleErrorsException(Collection<Throwable> errors) {
		throwables = errors;
		for (Throwable t : throwables) {
			if (t instanceof NullPointerException) {
				t.printStackTrace();
				continue;
			}
			addSuppressed(t);
		}
	}
}
