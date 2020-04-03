package GoApp;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;

import com.jcraft.jsch.JSchException;

import DataQuery.DataQuery;

import GoApp.ListingCore.BastionToRds;
import JLog2.JLog;

public class Setup {
	
	public static final String APPLICATION_NAME = "GoApp";
	
	public static Path getPath() {
		
		Path userHome = getUserHome();
		Path path = Paths.get(userHome.toString(), APPLICATION_NAME);
		
		if (!path.toFile().exists())
			path.toFile().mkdirs();
		
		return path;
	}
	
	public static Path getUserHome() {
		
		String userHome = System.getProperty("user.home");
		if (userHome == null || userHome.length() < 2) {
			
			try {
				userHome = new File(Setup.class.getProtectionDomain()
						.getCodeSource().getLocation().toURI()).getPath();
			} catch (URISyntaxException exc) {
				userHome = "/";
			}
			
		}
		
		return Paths.get(userHome);
	}
	
	public static void prepare() throws Exception {
		
		JLog.fine("Startup Test:");
		prepareConfigurationFile();
		prepareDirectories();
		prepareExternalDatabase();
//		startSSHTunnel();
		prepareExternalDatabase2();
	}
	
	private static void startSSHTunnel() throws JSchException {

		GoApp.UserInterface.GoApp.onUiLoad.add(new Runnable() {
			public void run() {
				JLog.fine("SSH Tunnel:");
				try { BastionToRds.connect(); }
				catch (Exception exc) { JLog.printStackTrace(exc); }
				JLog.fine("Ok");
			}
		});
		
		GoApp.UserInterface.GoApp.onUiStop.add(new Runnable() {
			public void run() {
				try { BastionToRds.disconnect(); }
				catch (Exception exc) { JLog.printStackTrace(exc); }
			}
		});
	}
	
	private static void prepareDirectories() throws Exception {
		
		JLog.fine("Directories:");
		Path exports = Paths.get(Configuration.getString("directories.exports"));
		
		if (!exports.toFile().exists()) {
			if (!exports.toFile().mkdirs())
				throw new IOException("Unable to create directory: " + exports.toString());
		}
		JLog.fine("Ok");
	}
	
	private static void prepareExternalDatabase() throws SQLException {

		JLog.fine("Local DB:");
		DataQuery dq = new DataQuery(Configuration.getString("database.local.host"),
				Configuration.getString("database.local.user"), Configuration.getString("database.local.password"));
		
		String query = "SELECT COUNT(*) AS `countAssets` FROM `replication`.`asset`";
		
		try {
			
			dq.query(query);
			dq.next();
			dq.getInt("countAssets");
			dq.close();
			
		} catch (SQLException exc) {

			dq.close();
			throw exc;
		}
		JLog.fine("Ok");
	}
	
	private static void prepareExternalDatabase2() throws SQLException, JSchException {
		
		JLog.fine("Magento DB:");
//		BastionToRds.connect();

		DataQuery dq = MageDb.getDQ();
		String query = "SELECT COUNT(*) AS `ProductCount` FROM "
				+ MageDb.table("catalog_product_entity");
		
		try {
			
			dq.query(query);
			dq.next();
			dq.getInt("ProductCount");
			dq.close();
			
		} catch (SQLException exc) {

			System.out.println(query);
			dq.close();
//			BastionToRds.disconnect();
			throw exc;
		}
		
//		BastionToRds.disconnect();
		JLog.fine("Ok");
	}
	
	private static void prepareConfigurationFile() throws Exception {
		
		JLog.fine("Configuration: ");
		Configuration.reset();
		
		if (!Configuration.isReady())
			Configuration.createFile();
		
		JLog.fine("Ok");
	}

	
}

