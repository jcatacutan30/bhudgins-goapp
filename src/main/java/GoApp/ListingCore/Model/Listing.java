package GoApp.ListingCore.Model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;

import javax.naming.OperationNotSupportedException;

import GoApp.ListingCore.Generation.Filtering;
import JLog2.JLog;
import GoApp.ListingCore.Progress;
import GoApp.ListingCore.Entities.Brand;
import GoApp.ListingCore.Entities.Design;
import GoApp.ListingCore.Entities.DeviceCase;
import GoApp.ListingCore.Entities.G3dCustom;
import GoApp.ListingCore.Entities.Lineup;

public class Listing {
	
	private Lineup lineup;
	private boolean isParent = false;
	private Long productId;
	
	private boolean isG3dCustom = false;

	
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
	
	
	
	public ListingProgress listingProgress;
	public Collection<Throwable> errors = new ArrayList<>();
	public Filter filter = new Filter();
	

	/**
	 * Variation Listing Constructor
	 * @param designId
	 * @param deviceCaseId
	 * @param lineup
	 * @throws Exception
	 */
	public Listing(Design dsn, Long deviceCaseId, Lineup lineup) throws Exception {
		
		design = dsn;
		deviceCase = DeviceCase.collection.getById(deviceCaseId);
		this.lineup = lineup;
		setIsG3dCustom();
	}
	
	
	/**
	 * Parent Listing Constructor
	 * @param lineupId
	 * @throws Exception
	 */
	public Listing(Long lineupId, Progress progress) throws Exception {
		
		listingProgress = new ListingProgress(progress);
		lineup = Lineup.collection.getById(lineupId);
		isParent = true;
		setIsG3dCustom();


		/**
		 * 1 - Full Lineup
		 * 2 - Variations
		 * 5 - CatalogProduct
		 * 4 - Data
		 * 2 - Images
		 */
		listingProgress.incrementTotal(14);
		
	}
	
	private void setIsG3dCustom() throws Exception {

		isG3dCustom = false;
		
		Brand brn = null;
		
		try {
			brn = Brand.collection.getById(lineup.getBrandId());
		} catch (Exception exc) {
			
			JLog.error("Unable to find brand for " + lineup.getCode());
			throw exc;
		}
		
		if (!brn.isCustom())
			return;
		
		try {
			G3dCustom.collection.getBySku(getSku());
			isG3dCustom = true;
		} catch(NoSuchElementException exc) { }
	}
	
	public void setProductId(Long id) {
		productId = id;
	}
	
	public String getSku() throws OperationNotSupportedException {
		
		if (this.isParent())
			return lineup.getCode();
		
		return getDevice().getCode() + "-"
				+ getLineup().getCode() + "-" 
				+ getDesign().getCode();
	}
	
	public Long getProductId() {
		return productId;
	}
	
	private void parentOnlyOperation() throws OperationNotSupportedException {
		if (!isParent())
			throw new OperationNotSupportedException("Operation not supported in children listing");
	}
	
	private void nonParentOperation() throws OperationNotSupportedException {
		if (isParent())
			throw new OperationNotSupportedException("Operation not supported in a parent listing");
	}
	
	public void populateChildren() throws Exception {
		
		parentOnlyOperation();
		
		Collection<Design> designs = Design.collection.getByLineupID(lineup.getId());
		JLog.debug(lineup.getCode() + " (" + designs.size() + " designs)");
		
		for (Design design : designs) {
			
			for (Long dcId : deviceCases) {
				
				Long cId = DeviceCase.collection.getById(dcId)
						.getCase().getId();
				
				if (design.isApproved(cId)) {
					children.add(new Listing(design, dcId, lineup));
				}
			}
		}
		
		// Filtering 
		List<Listing> filtered = new ArrayList<>();
		
		for (Listing child : children) {
			if (Filtering.filter(child))
				filtered.add(child);
		}
		
		for (Listing child : filtered)
			children.remove(child);
		
		
		
		// Children Count Check
		if (children.size() == 0)
			throw new Exception("No designs available/approved for " + lineup.getCode());
		
		JLog.fine(getLineup().getCode() + " - " + children.size() + " children");
		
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
	
	public boolean isG3dCustom() {
		return isG3dCustom;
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
	
	public void addError(Throwable thr) {
		errors.add(thr);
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

	public void dispose() {
		
		deviceCases.clear();
		deviceCase = null;
		
		if (isParent()) {
			
			for (Listing child : children)
				child.dispose();
			children.clear();
		}
		
		if (design != null) {
			design.dispose();
			design = null;
		}
		
		if (lineup != null) {
			lineup.dispose();
			lineup = null;
		}
	}
}
