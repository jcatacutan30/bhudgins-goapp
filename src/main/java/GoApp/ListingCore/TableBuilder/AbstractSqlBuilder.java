package GoApp.ListingCore.TableBuilder;

import java.util.List;

import JLog2.JLog;

public abstract class AbstractSqlBuilder<T> {
	
	private Long bytesLimit = 500_000L;
	
	public AbstractSqlBuilder() {
		clear();
	}
	
	protected abstract String getInitialSql();
	protected abstract StringBuilder getStringBuilder();
	protected abstract List<T> getValues();
	protected abstract T addItem(Object... item) throws Exception;
	abstract protected void query() throws Exception;
	
	protected void clear() {
		
		getValues().clear();
		getStringBuilder().delete(0, getStringBuilder().length());
		getStringBuilder().append(getInitialSql());
	}
	
	public void setSqlBytesLimit(Long bytes) {
		bytesLimit = bytes;
	}
	
	public void add (Object... item) throws Exception {
		
		T value = addItem(item);
		
		if (value != null)
			getValues().add(value);
		
		if (getStringBuilder().toString()
				.getBytes().length >= bytesLimit)
			process();
	}
	
	public void done() throws Exception {
		
		if (getStringBuilder().length() == getInitialSql().length())
			return;
		
		process();
	}
	
	private void process() throws Exception {

		String log = "SQL size: " + getStringBuilder().toString().getBytes().length
				+ System.lineSeparator() + getStringBuilder().substring(0, 100) + "...";
		
		JLog.debug(log);
		query();
		clear();
	}
}
