package GoApp.ListingCore.Model;

import java.rmi.NoSuchObjectException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

import javax.naming.OperationNotSupportedException;

import GoApp.ListingCore.MissingTitleException;
import GoApp.ListingCore.Generation.Title;
import GoApp.ListingCore.Generation.Images.Image;
import GoApp.Writer.ListingCSVHeader;
import JLog2.JLog;
import GoApp.ListingCore.Entities.Brand;
import GoApp.ListingCore.Entities.Case;
import GoApp.ListingCore.Entities.Design;
import GoApp.ListingCore.Entities.DeviceCase;
import GoApp.ListingCore.Entities.Lineup;

public class Listing {
	
	public static Locale defaultLocale = Locale.UK;
	
	private Lineup lineup;
	private boolean isParent = false;
	private HashMap<String, Object> properties = new HashMap<>();

	
	/*
	 * Parent Only Properties
	 * 
	 */
	private Collection<Long> deviceCases = new ArrayList<>();
	private Collection<Listing> children = new ArrayList<>();
	
	
	/* 
	 * Child Only Properties
	 * 
	 */
	private Design design;
	private DeviceCase deviceCase;
	

	
	/*
	 * Class Methods
	 */
	public Listing(Long designId, Long deviceCaseId, Lineup lineup) throws Exception {
		
		design = Design.collection.getById(designId);
		deviceCase = DeviceCase.collection.getById(deviceCaseId);
		this.lineup = lineup;
	}
	
	public Listing(Long lineupId) throws Exception {
		
		lineup = Lineup.collection.getById(lineupId);
		isParent = true;
	}
	
	private void parentOnlyOperation() throws OperationNotSupportedException {
		if (!isParent())
			throw new OperationNotSupportedException("Operation not supported in children listing");
	}
	
	private void nonParentOperation() throws OperationNotSupportedException {
		if (isParent())
			throw new OperationNotSupportedException("Operation not supported in a parent listing");
	}
	
	public void setProperty(String key, Object value) {
		properties.put(key, value);
	}
	
	public Object getProperty(String key) {
		return properties.get(key);
	}
	
	public void populateData() throws Exception {
		
		parentOnlyOperation();
		
		Collection<Design> designs = Design.collection.getByLineupID(lineup.getId());
		JLog.debug(lineup.getCode() + " (" + designs.size() + " designs)");
		
		for (Design design : designs) {
			for (Long dcId : deviceCases) {
				Long cId = DeviceCase.collection.getById(dcId).getCase().getId();
				if (design.isApproved(cId)) {
					Listing child = new Listing(design.getId(), dcId, lineup);
					children.add(child);
				}
			}
		}
		
		if (children.size() == 0)
			JLog.fine("No designs available/approved for " + lineup.getCode());
		
		Brand brand = Brand.collection.getById(lineup.getBrandId());
		
		Collection<String> brandTitles;
		try { brandTitles = Brand.collection.getTitle(brand.getId(), defaultLocale); }
		catch (NoSuchObjectException exc) { throw new MissingTitleException(
				MissingTitleException.Title.Brand, defaultLocale.language); }

		Collection<String> lineupTitles;
		try { lineupTitles = lineup.getTitles(defaultLocale); }
		catch (Exception exc) { throw new MissingTitleException(
				MissingTitleException.Title.Lineup, defaultLocale.language); }
		
		String variationLabels = "designs_" + lineup.getCode().toLowerCase() + "=Design,case_type=Case Type,device=Device";
		Collection<String> variations = new ArrayList<>();
		Double lowestPrice = Double.MAX_VALUE;
		
		for (Listing child : children) {
			
			String childSku = child.deviceCase.getCode() + "-"
					+ child.lineup.getCode() + "-"  + child.design.getCode();
			
			JLog.fine("Processing " + childSku);
			
			Collection<String> designTitles;
			try { designTitles = child.design.getTitles(defaultLocale); }
			catch (Exception exc) { throw new MissingTitleException(
					MissingTitleException.Title.Design, defaultLocale.language); }

			Collection<String> caseTitles;
			try { caseTitles = Case.collection.getTitle(child.deviceCase.getCase().getId(), defaultLocale); }
			catch (Exception exc) { throw new MissingTitleException(
					MissingTitleException.Title.Case, defaultLocale.language); }
			
			Double price = null;
			
			try { price = Price.get(defaultLocale.currency, child.deviceCase.getCase().getId(),
					child.deviceCase.getDevice().getDisplayCategoryId(), brand.priceCategoryId()); }
			catch (Exception exc) {
				throw new Exception("Unable to get price for " + childSku);
			}
			
			Description desc = Description.get(child.lineup.getBrandId(),
					child.deviceCase.getCase().getId(), defaultLocale);
			String title = Title.generate(brandTitles, lineupTitles, designTitles,
					caseTitles, child.deviceCase.getDevice().getName());
			String attributes = "designs_" + lineup.getCode().toLowerCase() + "=" + child.design.getCode()
					+ ",case_type=" + child.deviceCase.getCase().getCode()
					+ ",device=" + child.deviceCase.getDevice().getCode();

			JLog.debug("Setting images for " + childSku);
			HashMap<Integer, String> images = Image.get(child.getDesign(), child.getDevice().getCase(), child.getDevice().getDevice());
			
			child.setProperty(ListingCSVHeader.Sku.label, childSku);
			child.setProperty(ListingCSVHeader.Name.label, title);
			child.setProperty(ListingCSVHeader.Description.label, desc.getDescription());
			child.setProperty(ListingCSVHeader.Price.label, price);
			child.setProperty(ListingCSVHeader.UrlKey.label, title.replace(" ", "-").toLowerCase());
			child.setProperty(ListingCSVHeader.MetaTitle.label, title);
			child.setProperty(ListingCSVHeader.MetaKeywords.label, title);
			child.setProperty(ListingCSVHeader.MetaDescription.label, title);
			child.setProperty(ListingCSVHeader.AdditionalAttributes.label, attributes);
			
			if (images.size() > 0)
				child.setProperty(ListingCSVHeader.CustomImagesHashMap.label, images);
			
			variations.add("sku=" + childSku + ",Designs_" + lineup.getCode().toUpperCase() + "="
					+ child.design.getCode() + ",case_type=" + child.getDevice().getCase().getCode()
					+ ",device=" + child.getDevice().getDevice().getCode());
			
			if (price < lowestPrice) {
				lowestPrice = price;
			}
		}

		String title = Title.generate(brandTitles, lineupTitles, null, null, null);
		
		JLog.debug("Setting images for " + lineup.getCode());
		HashMap<Integer, String> images = Image.get(brand, lineup);
		
		setProperty(ListingCSVHeader.Sku.label, lineup.getCode());
		setProperty(ListingCSVHeader.Name.label, title);
		setProperty(ListingCSVHeader.Description.label, title);
		setProperty(ListingCSVHeader.Visibility.label, "Catalog, Search");
		setProperty(ListingCSVHeader.Price.label, lowestPrice);
		setProperty(ListingCSVHeader.UrlKey.label, title.replace(" ", "-").toLowerCase());
		setProperty(ListingCSVHeader.MetaTitle.label, title);
		setProperty(ListingCSVHeader.MetaKeywords.label, title);
		setProperty(ListingCSVHeader.MetaDescription.label, title);
		setProperty(ListingCSVHeader.ProductType.label, "configurable");
		setProperty(ListingCSVHeader.ConfigurableVariationLabels.label, variationLabels);
		setProperty(ListingCSVHeader.ConfigurableVariations.label, String.join("|", variations));
		
		if (images.size() > 0)
			setProperty(ListingCSVHeader.CustomImagesHashMap.label, images);
	}
	
	public Design getDesign() throws OperationNotSupportedException {
		nonParentOperation();
		return design;
	}
	
	public DeviceCase getDevice() throws OperationNotSupportedException {
		nonParentOperation();
		return deviceCase;
	}
	
	public Lineup getLineup() {
		return lineup;
	}
	
	public boolean isParent() {
		return isParent;
	}
	
	public void addChild(Listing listing) throws OperationNotSupportedException {
		
		parentOnlyOperation();
		
		if (listing.lineup.getId() != lineup.getId())
			throw new OperationNotSupportedException("Cannot add child listing to a different lineup");
			
		children.add(listing);
	}

	public void addDevice(long deviceId) throws OperationNotSupportedException {
		
		parentOnlyOperation();
		deviceCases.add(deviceId);
	}

	public Collection<Listing> getChildren() throws OperationNotSupportedException {
		
		parentOnlyOperation();
		return children;
	}
	
	@Override
	public String toString() {
		
		String ret = "Child Listing";
		if (isParent()) ret = "Parent Listing";
		ret += " - " + lineup;
		
		if (!isParent())
			ret += ", " + design + ", " + deviceCase;
		else {
			
			for (Long dvcId : deviceCases) {
				try {
					ret += (", " + DeviceCase.collection.getById(dvcId));
				} catch (Exception exc) {
					return super.toString();
				}
			}
		}
		
		return ret;
	}

	public void clear() {
		
		if (isParent()) {
			lineup.clearTitles();
			for (Listing l : children)
				l.clear();
			children.clear();
		}
		else
			design.clearTitles();
	}
}
