package database;

public class statistics extends database {
	
	public int asset_count;
	public int building_count;
	public int liquidation_count;
	

	public int payment_count;
	public int account_count;
	public int acquisition_count;
	public int transfer_count;
	public int disposal_count;
	public int distribution_count;
	
	
	public double revenue;
	public double asset_value;
	public double liquidation_value;
	
	
	public statistics() {
		get_count();
		get_revenue();
	}
	
	public void refresh() {
		get_count();
		get_revenue();
	}
	
	void get_revenue() {
		revenue = payment.get_total_revenue();
		asset_value = asset.get_total_asset_value();
		liquidation_value = liquidation.get_total_liquidation_value();
	}
	
	void get_count() {
		asset_count = asset.get_asset_count();
		building_count = building.get_building_count();
		liquidation_count = liquidation.get_liquidation_count();
		
		payment_count = payment.get_payment_count();
		account_count = account.get_account_count();
		acquisition_count = acquisition.get_acquisition_count();
		transfer_count = transfer.get_transfer_count();
		disposal_count = disposal.get_disposal_count();
		distribution_count = distribution.get_distribution_count();
		
	}
	


}
