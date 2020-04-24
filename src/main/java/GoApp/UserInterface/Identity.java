package GoApp.UserInterface;

import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

public class Identity {
	
	public static final String MAIN_TABS = generateId();

	public static final String GENERATION_BUTTON = generateId();
	public static final String GENERATION_LINEUP_LIST_VIEW = generateId();
	public static final String GENERATION_DEVICE_LIST_VIEW = generateId();
	public static final String GENERATION_LINEUPS_SEARCH_FIELD = generateId();
	public static final String GENERATION_DEVICES_SEARCH_FIELD = generateId();
	
	
	
	public static Collection<String> db;
	
	private static synchronized String generateId() {
		
		if (db == null) db = new ArrayList<>();
	
		String str = UUID.randomUUID().toString();
		while (db.contains(str))
			str = UUID.randomUUID().toString();
		
		db.add(str);
		return str;
	}
}
