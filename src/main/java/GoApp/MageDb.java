package GoApp;

import com.jcraft.jsch.JSchException;

import DataQuery.DataQuery;
import GoApp.ListingCore.BastionToRds;

public class MageDb {

	public static final String host
		= "localhost:" + BastionToRds.getLocalPort();

	public static final String user
		= Configuration.getString("database.mage.user");

	public static final String password
		= Configuration.getString("database.mage.password");

	public static final String database
		= "MagentoDBNew"; // Configuration.getString("database.mage.database");
	
	public static final String tablePrefix
		= Configuration.getString("database.mage.table_prefix");
	
	public static DataQuery getDQ() throws JSchException {
		return new DataQuery(host, user, password);
//		return new DataQuery("192.168.20.202", "root", "ecell123$%^");
	}
	
	public static String table(String tblName) {
		return "`" + database + "`.`" + tablePrefix + tblName + "`";
	}
}
