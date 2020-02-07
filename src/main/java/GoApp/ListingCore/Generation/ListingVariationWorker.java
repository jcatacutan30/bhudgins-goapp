package GoApp.ListingCore.Generation;

import java.sql.SQLException;
import java.util.Collection;

import com.jcraft.jsch.JSchException;

import GoApp.MageDb;
import GoApp.ListingCore.Entities.Mage.LineupAttribute;
import GoApp.ListingCore.Model.Listing;
import JLog2.JLog;
import QueueProcess.AbstractFacilitator;
import QueueProcess.AbstractWorker;
import DataQuery.DataQuery;

public class ListingVariationWorker extends AbstractWorker<Listing> {

	public ListingVariationWorker(AbstractFacilitator<Listing> facilitator) {
		super(facilitator);
	}

	@Override
	protected void process(Listing item) throws Exception {
		try { _process(item); }
		catch(Exception exc) {
			item.addError(exc);
			throw exc;
		}
	}
	
private void _process(Listing item) throws Exception {
		
		JLog.fine("Fetching " + item.getLineup().getCode() + " designs");
		item.populateChildren();
		item.listingProgress.incrementProgress();
		
		if (item.getChildren().size() == 0)
			throw new Exception("No variation available for " + item.getLineup());
		
		JLog.fine("Creating " + item.getLineup().getCode() + " attribute");
		
		try {
<<<<<<< HEAD
//			LineupAttribute.create(item.getLineup(), item.getChildren());
=======
			LineupAttribute.create(item.getLineup(), item.getChildren());
>>>>>>> 9a96c878875970b39247ad2ddf5253a0b8b70b3c
		}
		finally {
			
			try { deleteInvalidOptions(); }
			catch (Exception exc) { JLog.printStackTrace(exc); }
		}
		
		item.listingProgress.incrementProgress();
	}
	
	private void deleteInvalidOptions() throws JSchException, SQLException {

		
		String sql = new StringBuilder("DELETE FROM ")
				.append(MageDb.table("eav_attribute_option"))
				.append(" WHERE `option_id` NOT IN (SELECT `option_id` FROM ").append(MageDb.table("eav_attribute_option_value")).append(")")
				.append(" AND `attribute_id` IN (SELECT `attribute_id` FROM ").append(MageDb.table("eav_attribute")).append(" WHERE `attribute_code` LIKE 'designs_%')")
				.toString();
		
<<<<<<< HEAD
		JLog.debug(sql);
=======
>>>>>>> 9a96c878875970b39247ad2ddf5253a0b8b70b3c
		DataQuery dq = MageDb.getDQ();
		dq.dataQuery(sql);
		dq.close();
	}

	@Override
	protected void processBatch(Collection<Listing> item) throws Exception { }

}
