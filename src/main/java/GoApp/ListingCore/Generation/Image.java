package GoApp.ListingCore.Generation;

import java.io.File;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import DataQuery.DataQuery;
import GoApp.Configuration;
import GoApp.ListingCore.Entities.Brand;
import GoApp.ListingCore.Entities.Case;
import GoApp.ListingCore.Entities.Design;
import GoApp.ListingCore.Entities.Device;
import GoApp.ListingCore.Entities.DeviceCase;
import GoApp.ListingCore.Entities.Lineup;
import GoApp.ListingCore.Model.Listing;

public class Image {
	
	private static final String imageBaseUrl = "/";
	private static final String staticImageBaseUrl = "/staticimages/features/";
	
	@Deprecated
	public static DeviceCase __getMainDeviceCase(Collection<DeviceCase> deviceCases,
			List<String> preferredCase, List<String> preferredDevice) throws Exception {
		
		for (String pci : preferredCase) {
			for (String pdi : preferredDevice) {
				
				if (deviceCases.stream().filter(dc -> dc.getDevice().getCode().equalsIgnoreCase(pdi)
						&& dc.getCase().getCode().equalsIgnoreCase(pci)).count() > 0) {
					return deviceCases.stream().filter(dc -> dc.getDevice().getCode().equalsIgnoreCase(pdi)
							&& dc.getCase().getCode().equalsIgnoreCase(pci)).findFirst().get();
				}
			}
		}
		
		return deviceCases.stream().findAny().get();
	}
	
	private static DeviceCase getStaticDeviceCase(Collection<DeviceCase> deviceCases,
			List<String> preferredCase, List<String> preferredDevice) throws Exception {
		
		for (String pci : preferredCase) {
			for (String pdi : preferredDevice) {
				
				if (deviceCases.stream().filter(dc -> dc.getDevice().getCode().equalsIgnoreCase(pdi)
						&& dc.getCase().getCode().equalsIgnoreCase(pci)).count() > 0) {
					return deviceCases.stream().filter(dc -> dc.getDevice().getCode().equalsIgnoreCase(pdi)
							&& dc.getCase().getCode().equalsIgnoreCase(pci)).findFirst().get();
				}
			}
		}
		
		return deviceCases.stream().findAny().get();
	}
	
	private static Map<Long, Map<Long, Map<String, Collection<DeviceCase>>>> asmdcCache =
			new HashMap<>();
	
	/*
	 * Get Available Static & Main DeviceCase
	 *  
	 */
	private static Map<String, Collection<DeviceCase>> getASMDC(Brand brand, Lineup lineup) throws Exception {
		
		if (asmdcCache.containsKey(brand.getId()) &&
				asmdcCache.get(brand.getId()).containsKey(lineup.getId()))
			return asmdcCache.get(brand.getId()).get(lineup.getId());
		
		
		StringBuilder sql = new StringBuilder("SELECT `ProductColorID`, `MainUnitID`, `StaticUnitID`")
				.append(" FROM `headcase`.`tblDesignProductAvailability` AS `dpa`")
				.append(" LEFT JOIN `headcase`.`tblDesigns` AS `dsn` USING (`DesignID`)")
				.append(" LEFT JOIN `headcase`.`tblLineups` AS `lnp` USING (`LineupID`)")
				.append(" LEFT JOIN `cfxb2b_db`.`lineups_brand` AS `lnpBrn` USING (`LineupID`)")
				.append(" LEFT JOIN `cfxb2b_db`.`unit_groups` AS `untGrp` USING (`ProductColorID`)")
				.append(" WHERE `DesignStatus` = 1 AND `LineupStatus` = 1")
				.append(" AND (`IsApproved` = 1 OR `BrandID` IN (SELECT `BrandID` FROM `cfxb2b_db`.`brands` WHERE `Name` LIKE 'Head%'))")
				.append(" AND (`LineupID` = ").append(lineup.getId()).append(" OR `BrandID` = ").append(brand.getId()).append(")")
				.append(" AND `StaticUnitID` IS NOT NULL GROUP BY `untGrp`.`GroupID`;");
		
		
		DataQuery dq = new DataQuery(
				Configuration.getString("database.local.host"),
				Configuration.getString("database.local.user"),
				Configuration.getString("database.local.password"));
		
		dq.query(sql.toString());
		
		Collection<String> data = new ArrayList<>();
		
		while (dq.next()) {
			data.add(dq.getString("ProductColorID")
				+ "-" + dq.getString("StaticUnitID")
				+ "-" + dq.getString("MainUnitID"));
		}
		
		dq.close();

		Map<String, Collection<DeviceCase>> asmdc = new HashMap<>();
		asmdc.put("static", new ArrayList<>());
		asmdc.put("main", new ArrayList<>());
		
		for (String d : data) {
			
			String[] tmp = d.split("-");
			Long cid = Long.parseLong(tmp[0]);
			Long sdid = Long.parseLong(tmp[1]);
			Long mdid = Long.parseLong(tmp[2]);
			
			asmdc.get("static").addAll(DeviceCase.collection
					.getByCaseAndDevice(cid, sdid));
			
			asmdc.get("main").addAll(DeviceCase.collection
					.getByCaseAndDevice(cid, mdid));
		}
		
		if (!asmdcCache.containsKey(brand.getId()))
			asmdcCache.put(brand.getId(), new HashMap<>());
		
		if (!asmdcCache.get(brand.getId()).containsKey(lineup.getId()))
			asmdcCache.get(brand.getId()).put(lineup.getId(), asmdc);
		
		return asmdc;
	}

	public static HashMap<Integer, String> get(Brand brand, Lineup lineup,
			Collection<Listing> children) throws Exception {
		
		List<String> preferredCaseImage = Arrays
				.asList(new String[] { "HC", "HTPCR", "HLBWH", "HTPBK", "H6501" });
		
		List<String> preferredDeviceImage = Arrays
				.asList(new String[] { "IPH11PMAX", "IPH11", "IPHX" });
		
		Map<String, Collection<DeviceCase>> asmdc = getASMDC(brand, lineup);
		
		DeviceCase staticDeviceCase = getStaticDeviceCase(asmdc.get("static"),
				preferredCaseImage, preferredDeviceImage);
		
		Case staticCase = staticDeviceCase.getCase();
		Device staticDevice = staticDeviceCase.getDevice();

		HashMap<Integer, String> imageUrls = new HashMap<>();
		
		boolean isParentG3dCustom = false;
		for (Listing child : children) {
			if (child.isG3dCustom())
				isParentG3dCustom = true;
		}
		
		if (!isParentG3dCustom) {
			
			imageUrls.put(1, imageBaseUrl + Paths.get(lineup.getCode(),
					Paths.get(staticCase.getTypeCode(), staticCase.getColorCode(),
					staticDevice.getCode(), "2.jpg").toString().replace(File.separator, "-"))
					.toString().replace(File.separator, "/"));
			
			imageUrls.put(2, imageBaseUrl + Paths.get(lineup.getCode(),
					Paths.get(staticCase.getTypeCode(), staticCase.getColorCode(), 
					staticDevice.getCode(), "2A.jpg").toString().replace(File.separator, "-"))
					.toString().replace(File.separator, "/"));
		
//			Brand fpBrand = brand;
//			if (brand.getId() != brand.getFeaturePhotoBrandId()) {
//				Map<String, String> options = new HashMap<>();
//				options.put("requireTitle", "false");
//				Brand.collection.getById(brand.getFeaturePhotoBrandId(), options);
//			}
//			
//			String fpBrandCode = fpBrand.getCode().toLowerCase();
//			if (fpBrandCode.length() == 0
//					|| Brand.isHeadCaseDesigns(fpBrand.getId()))
//				fpBrandCode = "headcase";
			
			int ctr = 1;
			for (; ctr <= staticCase.getfeatureImageCount(); ctr++) {
				
				imageUrls.put((2+ctr), staticImageBaseUrl + Paths.get("2020",
						Paths.get(staticCase.getTypeCode(), staticCase.getColorCode(), 
						staticDevice.getCode(), ctr + "-EN.jpg").toString().replace(File.separator, "-"))
						.toString().replace(File.separator, "/"));
			}
			
			// TODO - Add packaging image
			// Find which device is used per product first
			// ctr is outside of loop since the next number will be the packaging
		}
		
		return imageUrls;
	}
	
	public static HashMap<Integer, String> get(Design design, Case cse, Device device) throws Exception {

		Lineup lineup = Lineup.collection.getById(design.getLineupId());
		Brand brand = Brand.collection.getById(lineup.getBrandId());
		
		Map<String, Collection<DeviceCase>> asmdc = getASMDC(brand, lineup);
		
		List<String> preferredCaseImage = Arrays
				.asList(new String[] { cse.getCode() });
		
		List<String> preferredDeviceImage = Arrays
				.asList(new String[] { device.getCode(), "IPH12", "IPH11PMAX", "IPH11", "IPHX" });
		
		DeviceCase mainDeviceCase = getStaticDeviceCase(asmdc.get("main"),
				preferredCaseImage, preferredDeviceImage);
		
		Case mainCase = mainDeviceCase.getCase();
		Device mainDevice = mainDeviceCase.getDevice();
		
		HashMap<Integer, String> imageUrls = new HashMap<>();
		
		imageUrls.put(1, imageBaseUrl + Paths.get(lineup.getCode(), design.getCode(),
				Paths.get(cse.getTypeCode(), cse.getColorCode(),
						device.getCode(), "1.jpg").toString().replace(File.separator, "-"))
				.toString().replace(File.separator, "/"));
		
		if (cse.hasStrawberry()) {
			
			imageUrls.put(2, imageBaseUrl + Paths.get(lineup.getCode(), design.getCode(),
					Paths.get(mainCase.getTypeCode(), mainCase.getColorCode(),
							mainDevice.getCode(), "2-EN.jpg").toString().replace(File.separator, "-"))
					.toString().replace(File.separator, "/"));
		}
		
		return imageUrls;
	}
	
	
	public static Boolean imageUrlExists(String path) throws IOException {
		
		URL url = new URL(path);
		HttpURLConnection huc = (HttpURLConnection) url.openConnection();
		huc.setRequestMethod("HEAD");
		 
		int responseCode = huc.getResponseCode();
		
		return (responseCode == HttpURLConnection.HTTP_OK);
	}

}
