package GoApp.ListingCore.Generation;

import java.util.Collection;

public abstract class AbstractCallback<T> {
	abstract public void call(Collection<T> object);
}
