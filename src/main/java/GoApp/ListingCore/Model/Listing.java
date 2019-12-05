package GoApp.ListingCore.Model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.naming.OperationNotSupportedException;

import GoApp.ListingCore.Generation.Filtering;
import JLog2.JLog;
import GoApp.ListingCore.Progress;
import GoApp.ListingCore.Entities.Design;
import GoApp.ListingCore.Entities.DeviceCase;
import GoApp.ListingCore.Entities.Lineup;

public class Listing {
	
	private Lineup lineup;
	private boolean isParent = false;
	private Long productId;

	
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
	public Listing(Long designId, Long deviceCaseId, Lineup lineup) throws Exception {
		
		design = Design.collection.getById(designId);
		deviceCase = DeviceCase.collection.getById(deviceCaseId);
		this.lineup = lineup;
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


		/**
		 * 1 - Full Lineup
		 * 2 - Variations
		 * 5 - CatalogProduct
		 * 5 - Data
		 * 2 - Images
		 */
		listingProgress.incrementTotal(15);
		
	}
	
	public void setProductId(Long id) {
		productId = id;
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
					Listing child = new Listing(design.getId(), dcId, lineup);
					children.add(child);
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
