package database;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class repositories extends database{
	
	public ArrayList<account> account_list = new ArrayList<>(); // id starts at 0
	public ArrayList<access_level> access_levels = new ArrayList<>(); // id starts at 0
	public ArrayList<asset> asset_list = new ArrayList<>(); // id starts at 1000
	public ArrayList<building> buildings_list = new ArrayList<>(); // id starts at 2000
	public ArrayList<liquidation> liquidations_list = new ArrayList<>(); // id starts at 3000
	public ArrayList<receiver> receivers_list = new ArrayList<>(); // id starts at 4000
	
	public ArrayList<transfer> transfers_list = new ArrayList<>(); // id starts at 100
	public ArrayList<acquisition> acquisitions_list = new ArrayList<>(); // id starts at 100
	public ArrayList<distribution> distributions_list = new ArrayList<>(); // id starts at 100
	public ArrayList<disposal> disposals_list = new ArrayList<>(); // id starts at 100
	public ArrayList<payment> payment_list = new ArrayList<>(); // id starts at 100
	
	// Generic fallback (rarely used)
	public static String sortby[] = {"ID - Ascending", "ID - Descending", "Asset Name - Ascending", "Asset Name - Descending", "Creation Date - Ascending", "Creation Date - Descending"};

	// Dedicated sort options per panel/log to ensure UI labels match sort methods
	public static String assetSortBy[] = {"ID - Ascending", "ID - Descending", "Asset Name - Ascending", "Asset Name - Descending", "Price - Ascending", "Price - Descending", "Quantity - Ascending", "Quantity - Descending", "Status - Ascending", "Status - Descending", "Acquisition Date - Ascending", "Acquisition Date - Descending", "Expiration Date - Ascending", "Expiration Date - Descending"};

	public static String accountSortBy[] = {"ID - Ascending", "ID - Descending", "First Name - Ascending", "First Name - Descending", "Last Name - Ascending", "Last Name - Descending", "Email - Ascending", "Email - Descending", "Access Level - Ascending", "Access Level - Descending"};

	// Building-specific sort options
	public static String buildingSortBy[] = {"ID - Ascending", "ID - Descending", "Building Name - Ascending", "Building Name - Descending", "Type - Ascending", "Type - Descending", "Asset Count - Ascending", "Asset Count - Descending"};

	public static String liquidationSortBy[] = {"ID - Ascending", "ID - Descending", "Asset Name - Ascending", "Asset Name - Descending", "Price - Ascending", "Price - Descending", "Quantity - Ascending", "Quantity - Descending", "Creation Date - Ascending", "Creation Date - Descending", "Status - Ascending", "Status - Descending"};

	public static String transferSortBy[] = {"ID - Ascending", "ID - Descending", "Asset Name - Ascending", "Asset Name - Descending", "Transfer Date - Ascending", "Transfer Date - Descending", "From Building - Ascending", "From Building - Descending", "To Building - Ascending", "To Building - Descending"};

	public static String distributionSortBy[] = {"ID - Ascending", "ID - Descending", "Asset Name - Ascending", "Asset Name - Descending", "Receiver Name - Ascending", "Receiver Name - Descending", "Quantity - Ascending", "Quantity - Descending", "Date - Ascending", "Date - Descending"};

	public static String disposalSortBy[] = {"ID - Ascending", "ID - Descending", "Asset Name - Ascending", "Asset Name - Descending", "Quantity - Ascending", "Quantity - Descending", "Date - Ascending", "Date - Descending"};

	public static String receiverSortBy[] = {"ID - Ascending", "ID - Descending", "First Name - Ascending", "First Name - Descending", "Last Name - Ascending", "Last Name - Descending", "Email - Ascending", "Email - Descending"};

	public static String acquisitionSortBy[] = {"ID - Ascending", "ID - Descending", "Asset Name - Ascending", "Asset Name - Descending", "Creation Date - Ascending", "Creation Date - Descending"};

	public static String paymentSortBy[] = {"ID - Ascending", "ID - Descending", "Asset Name - Ascending", "Asset Name - Descending", "Creation Date - Ascending", "Creation Date - Descending", "Receiver Name - Ascending", "Receiver Name - Descending", "Quantity - Ascending", "Quantity - Descending"};
	
	public repositories() {
		refreshRepositories();
	}
	
	
	public void refreshRepositories() {
		// clear existing collections to avoid duplicates on multiple refreshes
		account_list.clear();
		asset_list.clear();
		buildings_list.clear();
		liquidations_list.clear();
		receivers_list.clear();
		transfers_list.clear();
		acquisitions_list.clear();
		distributions_list.clear();
		disposals_list.clear();
		payment_list.clear();
		
		try {
			Connection conn = connect();
			// Your SQL query to retrieve all accounts
			String sql = "SELECT account_id FROM account";
			var stmt = conn.prepareStatement(sql);
			var rs = stmt.executeQuery();
			while (rs.next()) {
				account_list.add(new account(rs.getInt("account_id")));
			}
			
			sql = "SELECT asset_id FROM assets";
			stmt = conn.prepareStatement(sql);
			rs = stmt.executeQuery();
			while (rs.next()) {
				asset_list.add(new asset(rs.getInt("asset_id")));
			}
			
			sql = "SELECT building_id FROM buildings";
			stmt = conn.prepareStatement(sql);
			rs = stmt.executeQuery();
			while (rs.next()) {
				buildings_list.add(new building(rs.getInt("building_id")));
			}
			
			sql = "SELECT liquidation_id FROM liquidation_log";
			stmt = conn.prepareStatement(sql);
			rs = stmt.executeQuery();
			while (rs.next()) {
				liquidations_list.add(new liquidation(rs.getInt("liquidation_id")));
			}
			
			sql = "SELECT receiver_id FROM receiver";
			stmt = conn.prepareStatement(sql);
			rs = stmt.executeQuery();
			while (rs.next()) {
				receivers_list.add(new receiver(rs.getInt("receiver_id")));
			}
			
			sql = "SELECT transfer_id FROM transfer_log";
			stmt = conn.prepareStatement(sql);
			rs = stmt.executeQuery();
			while (rs.next()) {
				transfers_list.add(new transfer(rs.getInt("transfer_id")));
			}
			
			sql = "SELECT acquisition_id FROM acquision_log";
			stmt = conn.prepareStatement(sql);
			rs = stmt.executeQuery();
			while (rs.next()) {
				acquisitions_list.add(new acquisition(rs.getInt("acquisition_id")));
			}
			
			sql = "SELECT distribution_id FROM distribution_log";
			stmt = conn.prepareStatement(sql);
			rs = stmt.executeQuery();
			while (rs.next()) {
				distributions_list.add(new distribution(rs.getInt("distribution_id")));
			}
			
			sql = "SELECT disposal_id FROM disposal_log";
			stmt = conn.prepareStatement(sql);
			rs = stmt.executeQuery();
			while (rs.next()) {
				disposals_list.add(new disposal(rs.getInt("disposal_id")));
			}
			
			sql = "SELECT payment_id FROM payment_log";
			stmt = conn.prepareStatement(sql);
			rs = stmt.executeQuery();
			while (rs.next()) {
				// fix: populate payment_list (was mistakenly adding to distributions_list)
				payment_list.add(new payment(rs.getInt("payment_id")));
			}
			
			sql = "SELECT * FROM access_level";
			stmt = conn.prepareStatement(sql);
			rs = stmt.executeQuery();
			while (rs.next()) {
				access_levels.add(new access_level(rs.getInt("level")));
			}
			
		} catch (Exception e) {	
			System.out.println(e.getMessage());
		}
		
		
	}
	
	public int getBuildingAssetCount(int building_id) {
		int count = 0;
		
		for(asset a : asset_list) {
			if(a.building_id == building_id) count++;
		}
		
		return count;
	}
	
	
	public ArrayList<account>  search_account(int account_id, String account_name) {
		ArrayList<account> result = new ArrayList<>();
		for (account acc : account_list) {
			if (acc.id == account_id && account_id > 0) {
				result.add(acc);
			} else if (account_name != null && !account_name.isEmpty()) {
	            String fname = acc.fname != null ? acc.fname.toLowerCase() : "";
	            String lname = acc.lname != null ? acc.lname.toLowerCase() : "";
	            String keyword = account_name.toLowerCase(); // case-insensitive

	            if (fname.contains(keyword) || lname.contains(keyword) || acc.email.toLowerCase().equals(keyword)) {
	                result.add(acc);
	            }
	        }
		}
		return result;
	}

	// --- More sort methods for all logs ---
	public ArrayList<asset> sort_assets(String sort_by) {
		ArrayList<asset> result = new ArrayList<>();
		result.addAll(asset_list);
		if (sort_by == null) return result;

		switch (sort_by) {
			case "ID - Ascending":
				Collections.sort(result, Comparator.comparingInt(a -> a.asset_id));
				break;
			case "ID - Descending":
				Collections.sort(result, Comparator.comparingInt((asset a) -> a.asset_id).reversed());
				break;
			case "Asset Name - Ascending":
				Collections.sort(result, Comparator.comparing(a -> a.asset_name != null ? a.asset_name.toLowerCase() : ""));
				break;
			case "Asset Name - Descending":
				Collections.sort(result, Comparator.comparing((asset a) -> a.asset_name != null ? a.asset_name.toLowerCase() : "").reversed());
				break;
			case "Price - Ascending":
				Collections.sort(result, Comparator.comparingDouble(a -> a.asset_price));
				break;
			case "Price - Descending":
				Collections.sort(result, Comparator.comparingDouble((asset a) -> a.asset_price).reversed());
				break;
			case "Quantity - Ascending":
				Collections.sort(result, Comparator.comparingInt(a -> a.asset_quantity));
				break;
			case "Quantity - Descending":
				Collections.sort(result, Comparator.comparingInt((asset a) -> a.asset_quantity).reversed());
				break;
			case "Status - Ascending":
				Collections.sort(result, Comparator.comparing(a -> a.asset_status != null ? a.asset_status.toLowerCase() : ""));
				break;
			case "Status - Descending":
				Collections.sort(result, Comparator.comparing((asset a) -> a.asset_status != null ? a.asset_status.toLowerCase() : "").reversed());
				break;
			case "Acquisition Date - Ascending":
				Collections.sort(result, Comparator.comparing(a -> a.acquisition_date));
				break;
			case "Acquisition Date - Descending":
				Collections.sort(result, Comparator.comparing((asset a) -> a.acquisition_date).reversed());
				break;
			case "Expiration Date - Ascending":
				Collections.sort(result, Comparator.comparing(a -> a.expiration_date));
				break;
			case "Expiration Date - Descending":
				Collections.sort(result, Comparator.comparing((asset a) -> a.expiration_date).reversed());
				break;
			default:
				break;
		}
		return result;
	}

	public ArrayList<account> sort_accounts(String sort_by) {
		ArrayList<account> result = new ArrayList<>();
		result.addAll(account_list);
		if (sort_by == null) return result;

		switch (sort_by) {
			case "ID - Ascending":
				Collections.sort(result, Comparator.comparingInt(a -> a.id));
				break;
			case "ID - Descending":
				Collections.sort(result, Comparator.comparingInt((account a) -> a.id).reversed());
				break;
			case "First Name - Ascending":
				Collections.sort(result, Comparator.comparing(a -> a.fname != null ? a.fname.toLowerCase() : ""));
				break;
			case "First Name - Descending":
				Collections.sort(result, Comparator.comparing((account a) -> a.fname != null ? a.fname.toLowerCase() : "").reversed());
				break;
			case "Last Name - Ascending":
				Collections.sort(result, Comparator.comparing(a -> a.lname != null ? a.lname.toLowerCase() : ""));
				break;
			case "Last Name - Descending":
				Collections.sort(result, Comparator.comparing((account a) -> a.lname != null ? a.lname.toLowerCase() : "").reversed());
				break;
			case "Email - Ascending":
				Collections.sort(result, Comparator.comparing(a -> a.email != null ? a.email.toLowerCase() : ""));
				break;
			case "Email - Descending":
				Collections.sort(result, Comparator.comparing((account a) -> a.email != null ? a.email.toLowerCase() : "").reversed());
				break;
			case "Access Level - Ascending":
				Collections.sort(result, Comparator.comparingInt(a -> a.access_lvl));
				break;
			case "Access Level - Descending":
				Collections.sort(result, Comparator.comparingInt((account a) -> a.access_lvl).reversed());
				break;
			default:
				break;
		}
		return result;
	}

	public ArrayList<building> sort_buildings(String sort_by) {
		ArrayList<building> result = new ArrayList<>();
		result.addAll(buildings_list);
		if (sort_by == null) return result;

		switch (sort_by) {
			case "ID - Ascending":
				Collections.sort(result, Comparator.comparingInt(b -> b.building_id));
				break;
			case "ID - Descending":
				Collections.sort(result, Comparator.comparingInt((building b) -> b.building_id).reversed());
				break;
			case "Building Name - Ascending":
				Collections.sort(result, Comparator.comparing(b -> b.buiding_name != null ? b.buiding_name.toLowerCase() : ""));
				break;
			case "Building Name - Descending":
				Collections.sort(result, Comparator.comparing((building b) -> b.buiding_name != null ? b.buiding_name.toLowerCase() : "").reversed());
				break;
			case "Type - Ascending":
				Collections.sort(result, Comparator.comparing(b -> b.building_type != null ? b.building_type.toLowerCase() : ""));
				break;
			case "Type - Descending":
				Collections.sort(result, Comparator.comparing((building b) -> b.building_type != null ? b.building_type.toLowerCase() : "").reversed());
				break;
			case "Asset Count - Ascending":
				Collections.sort(result, Comparator.comparingInt(b -> getBuildingAssetCount(b.building_id)));
				break;
			case "Asset Count - Descending":
				Collections.sort(result, Comparator.comparingInt((building b) -> getBuildingAssetCount(b.building_id)).reversed());
				break;
			default:
				break;
		}
		return result;
	}

	public ArrayList<liquidation> sort_liquidation_log(String sort_by) {
		ArrayList<liquidation> result = new ArrayList<>();
		result.addAll(liquidations_list);
		if (sort_by == null) return result;

		switch (sort_by) {
			case "ID - Ascending":
				Collections.sort(result, Comparator.comparingInt(l -> l.liquidation_id));
				break;
			case "ID - Descending":
				Collections.sort(result, Comparator.comparingInt((liquidation l) -> l.liquidation_id).reversed());
				break;
			case "Asset Name - Ascending":
				Collections.sort(result, Comparator.comparing(l -> l.asset_info != null && l.asset_info.asset_name != null ? l.asset_info.asset_name.toLowerCase() : ""));
				break;
			case "Asset Name - Descending":
				Collections.sort(result, Comparator.comparing((liquidation l) -> l.asset_info != null && l.asset_info.asset_name != null ? l.asset_info.asset_name.toLowerCase() : "").reversed());
				break;
			case "Price - Ascending":
				Collections.sort(result, Comparator.comparingDouble(l -> l.liquidation_price));
				break;
			case "Price - Descending":
				Collections.sort(result, Comparator.comparingDouble((liquidation l) -> l.liquidation_price).reversed());
				break;
			case "Quantity - Ascending":
				Collections.sort(result, Comparator.comparingInt(l -> l.liquidation_quantity));
				break;
			case "Quantity - Descending":
				Collections.sort(result, Comparator.comparingInt((liquidation l) -> l.liquidation_quantity).reversed());
				break;
			case "Creation Date - Ascending":
				Collections.sort(result, Comparator.comparing(l -> l.liquidation_date));
				break;
			case "Creation Date - Descending":
				Collections.sort(result, Comparator.comparing((liquidation l) -> l.liquidation_date).reversed());
				break;
			case "Status - Ascending":
				Collections.sort(result, Comparator.comparing(l -> l.liquidation_status != null ? l.liquidation_status.toLowerCase() : ""));
				break;
			case "Status - Descending":
				Collections.sort(result, Comparator.comparing((liquidation l) -> l.liquidation_status != null ? l.liquidation_status.toLowerCase() : "").reversed());
				break;
			default:
				break;
		}
		return result;
	}

	public ArrayList<transfer> sort_transfer_log(String sort_by) {
		ArrayList<transfer> result = new ArrayList<>();
		result.addAll(transfers_list);
		if (sort_by == null) return result;

		switch (sort_by) {
			case "ID - Ascending":
				Collections.sort(result, Comparator.comparingInt(t -> t.transfer_id));
				break;
			case "ID - Descending":
				Collections.sort(result, Comparator.comparingInt((transfer t) -> t.transfer_id).reversed());
				break;
			case "Asset Name - Ascending":
				Collections.sort(result, Comparator.comparing(t -> {
					var a = getAssetById(t.asset_id);
					return a != null && a.asset_name != null ? a.asset_name.toLowerCase() : "";
				}));
				break;
			case "Asset Name - Descending":
				Collections.sort(result, Comparator.comparing((transfer t) -> {
					var a = getAssetById(t.asset_id);
					return a != null && a.asset_name != null ? a.asset_name.toLowerCase() : "";
				}).reversed());
				break;
			case "Transfer Date - Ascending":
				Collections.sort(result, Comparator.comparing(t -> t.transfer_date));
				break;
			case "Transfer Date - Descending":
				Collections.sort(result, Comparator.comparing((transfer t) -> t.transfer_date).reversed());
				break;
			case "From Building - Ascending":
				Collections.sort(result, Comparator.comparing(t -> {
					var b = getBuildingById(t.building_id_from);
					return b != null && b.buiding_name != null ? b.buiding_name.toLowerCase() : "";
				}));
				break;
			case "From Building - Descending":
				Collections.sort(result, Comparator.comparing((transfer t) -> {
					var b = getBuildingById(t.building_id_from);
					return b != null && b.buiding_name != null ? b.buiding_name.toLowerCase() : "";
				}).reversed());
				break;
			case "To Building - Ascending":
				Collections.sort(result, Comparator.comparing(t -> {
					var b = getBuildingById(t.building_id_to);
					return b != null && b.buiding_name != null ? b.buiding_name.toLowerCase() : "";
				}));
				break;
			case "To Building - Descending":
				Collections.sort(result, Comparator.comparing((transfer t) -> {
					var b = getBuildingById(t.building_id_to);
					return b != null && b.buiding_name != null ? b.buiding_name.toLowerCase() : "";
				}).reversed());
				break;
			default:
				break;
		}
		return result;
	}

	public ArrayList<distribution> sort_distribution_log(String sort_by) {
		ArrayList<distribution> result = new ArrayList<>();
		result.addAll(distributions_list);
		if (sort_by == null) return result;

		switch (sort_by) {
			case "ID - Ascending":
				Collections.sort(result, Comparator.comparingInt(d -> d.distribution_id));
				break;
			case "ID - Descending":
				Collections.sort(result, Comparator.comparingInt((distribution d) -> d.distribution_id).reversed());
				break;
			case "Asset Name - Ascending":
				Collections.sort(result, Comparator.comparing(d -> {
					var a = getAssetById(d.asset_id);
					return a != null && a.asset_name != null ? a.asset_name.toLowerCase() : "";
				}));
				break;
			case "Asset Name - Descending":
				Collections.sort(result, Comparator.comparing((distribution d) -> {
					var a = getAssetById(d.asset_id);
					return a != null && a.asset_name != null ? a.asset_name.toLowerCase() : "";
				}).reversed());
				break;
			case "Receiver Name - Ascending":
				Collections.sort(result, Comparator.comparing(d -> {
					var r = getReceiverById(d.receiver_id);
					return r != null && r.fname != null ? r.fname.toLowerCase() : "";
				}));
				break;
			case "Receiver Name - Descending":
				Collections.sort(result, Comparator.comparing((distribution d) -> {
					var r = getReceiverById(d.receiver_id);
					return r != null && r.fname != null ? r.fname.toLowerCase() : "";
				}).reversed());
				break;
			case "Quantity - Ascending":
				Collections.sort(result, Comparator.comparingInt(d -> d.distribution_quantity));
				break;
			case "Quantity - Descending":
				Collections.sort(result, Comparator.comparingInt((distribution d) -> d.distribution_quantity).reversed());
				break;
			case "Date - Ascending":
				Collections.sort(result, Comparator.comparing(d -> d.distribution_date));
				break;
			case "Date - Descending":
				Collections.sort(result, Comparator.comparing((distribution d) -> d.distribution_date).reversed());
				break;
			default:
				break;
		}
		return result;
	}

	public ArrayList<disposal> sort_disposal_log(String sort_by) {
		ArrayList<disposal> result = new ArrayList<>();
		result.addAll(disposals_list);
		if (sort_by == null) return result;

		switch (sort_by) {
			case "ID - Ascending":
				Collections.sort(result, Comparator.comparingInt(d -> d.disposal_id));
				break;
			case "ID - Descending":
				Collections.sort(result, Comparator.comparingInt((disposal d) -> d.disposal_id).reversed());
				break;
			case "Asset Name - Ascending":
				Collections.sort(result, Comparator.comparing(d -> {
					var a = getAssetById(d.asset_id);
					return a != null && a.asset_name != null ? a.asset_name.toLowerCase() : "";
				}));
				break;
			case "Asset Name - Descending":
				Collections.sort(result, Comparator.comparing((disposal d) -> {
					var a = getAssetById(d.asset_id);
					return a != null && a.asset_name != null ? a.asset_name.toLowerCase() : "";
				}).reversed());
				break;
			case "Quantity - Ascending":
				Collections.sort(result, Comparator.comparingInt(d -> d.disposal_quantity));
				break;
			case "Quantity - Descending":
				Collections.sort(result, Comparator.comparingInt((disposal d) -> d.disposal_quantity).reversed());
				break;
			case "Date - Ascending":
				Collections.sort(result, Comparator.comparing(d -> d.disposal_date));
				break;
			case "Date - Descending":
				Collections.sort(result, Comparator.comparing((disposal d) -> d.disposal_date).reversed());
				break;
			default:
				break;
		}
		return result;
	}

	public ArrayList<receiver> sort_receivers(String sort_by) {
		ArrayList<receiver> result = new ArrayList<>();
		result.addAll(receivers_list);
		if (sort_by == null) return result;

		switch (sort_by) {
			case "ID - Ascending":
				Collections.sort(result, Comparator.comparingInt(r -> r.receiver_id));
				break;
			case "ID - Descending":
				Collections.sort(result, Comparator.comparingInt((receiver r) -> r.receiver_id).reversed());
				break;
			case "First Name - Ascending":
				Collections.sort(result, Comparator.comparing(r -> r.fname != null ? r.fname.toLowerCase() : ""));
				break;
			case "First Name - Descending":
				Collections.sort(result, Comparator.comparing((receiver r) -> r.fname != null ? r.fname.toLowerCase() : "").reversed());
				break;
			case "Last Name - Ascending":
				Collections.sort(result, Comparator.comparing(r -> r.lname != null ? r.lname.toLowerCase() : ""));
				break;
			case "Last Name - Descending":
				Collections.sort(result, Comparator.comparing((receiver r) -> r.lname != null ? r.lname.toLowerCase() : "").reversed());
				break;
			case "Email - Ascending":
				Collections.sort(result, Comparator.comparing(r -> r.email != null ? r.email.toLowerCase() : ""));
				break;
			case "Email - Descending":
				Collections.sort(result, Comparator.comparing((receiver r) -> r.email != null ? r.email.toLowerCase() : "").reversed());
				break;
			default:
				break;
		}
		return result;
	}
	
	public ArrayList<asset> search_asset(int asset_id, String asset_name) {
		ArrayList<asset> result = new ArrayList<>();
		for (asset ast : asset_list) {
			if (ast.asset_id == asset_id && asset_id > 0) {
				result.add(ast);
			} else if (ast.asset_name.contains(asset_name)) {
				result.add(ast);
			}
		}
		return result;
	}
	
	public ArrayList<building> search_building(int building_id, String building_name) {
		ArrayList<building> result = new ArrayList<>();
		for (building bld : buildings_list) {
			if (bld.building_id == building_id && building_id > 0) {
				result.add(bld);
			} else if (bld.buiding_name.contains(building_name)) {
				result.add(bld);
			}
		}
		return result;
	}
	
	public ArrayList<liquidation>  search_liquidation(int liquidation_id, String asset_name) {
		ArrayList<liquidation> result = new ArrayList<>();
		for (liquidation lqd : liquidations_list) {
			if (lqd.liquidation_id == liquidation_id && liquidation_id > 0) {
				result.add(lqd);
			} else if (lqd.asset_info.asset_name.contains(asset_name)) {
				result.add(lqd);
			}
		}
		return result;
	}
	
	public ArrayList<receiver>  search_receiver(int receiver_id, String receiver_name, String sort_by) {
		ArrayList<receiver> result = new ArrayList<>();
		for (receiver rcv : receivers_list) {
			if (rcv.receiver_id == receiver_id) {
				result.add(rcv);
			} else if (receiver_name != null && !receiver_name.isEmpty()) {
	            String fname = rcv.fname != null ? rcv.fname.toLowerCase() : "";
	            String lname = rcv.lname != null ? rcv.lname.toLowerCase() : "";
	            String keyword = receiver_name.toLowerCase(); // case-insensitive

	            if (fname.contains(keyword) || lname.contains(keyword) || rcv.email.toLowerCase().equals(keyword)) {
	                result.add(rcv);
	            }
	        }
		}
		return result;
	}
	
	public ArrayList<acquisition> sort_acquisition_log(String sort_by) {
		ArrayList<acquisition> result = new ArrayList<>();
		// Make a copy so original list order is not modified
		result.addAll(acquisitions_list);

		if (sort_by == null) return result;

		switch (sort_by) {
			case "ID - Ascending":
				Collections.sort(result, Comparator.comparingInt(a -> a.acquisition_id));
				break;
			case "ID - Descending":
				Collections.sort(result, Comparator.comparingInt((acquisition a) -> a.acquisition_id).reversed());
				break;
			case "Asset Name - Ascending":
				Collections.sort(result, Comparator.comparing(a -> {
					try {
						return a.asset.asset_name != null ? a.asset.asset_name.toLowerCase() : "";
					} catch (Exception e) {
						return "";
					}
				}));
				break;
			case "Asset Name - Descending":
				Collections.sort(result, Comparator.comparing((acquisition a) -> {
					try {
						return a.asset.asset_name != null ? a.asset.asset_name.toLowerCase() : "";
					} catch (Exception e) {
						return "";
					}
				}).reversed());
				break;
			case "Creation Date - Ascending":
				Collections.sort(result, Comparator.comparing(a -> a.acquision_date));
				break;
			case "Creation Date - Descending":
				Collections.sort(result, Comparator.comparing((acquisition a) -> a.acquision_date).reversed());
				break;
			default:
				// unknown sort, return unsorted copy
				break;
		}

		return result;
	}

	// --- Additional search helpers for other lists ---
	public ArrayList<transfer> search_transfer(int transfer_id, Integer asset_id) {
		ArrayList<transfer> result = new ArrayList<>();
		for (transfer t : transfers_list) {
			if (transfer_id > 0 && t.transfer_id == transfer_id) {
				result.add(t);
			} else if (asset_id != null && asset_id > 0 && t.asset_id == asset_id) {
				result.add(t);
			}
		}
		return result;
	}

	public ArrayList<acquisition> search_acquisition(int acquisition_id, String asset_name) {
		ArrayList<acquisition> result = new ArrayList<>();
		for (acquisition acq : acquisitions_list) {
			if (acq.acquisition_id == acquisition_id && acquisition_id > 0) {
				result.add(acq);
			} else if (asset_name != null && !asset_name.isEmpty()) {
				try {
					String an = acq.asset != null && acq.asset.asset_name != null ? acq.asset.asset_name.toLowerCase() : "";
					if (an.contains(asset_name.toLowerCase())) result.add(acq);
				} catch (Exception e) {
					// ignore malformed entries
				}
			}
		}
		return result;
	}

	public ArrayList<distribution> search_distribution(int distribution_id, String asset_or_receiver_name) {
		ArrayList<distribution> result = new ArrayList<>();
		for (distribution d : distributions_list) {
			if (d.distribution_id == distribution_id && distribution_id > 0) {
				result.add(d);
			} else if (asset_or_receiver_name != null && !asset_or_receiver_name.isEmpty()) {
				String key = asset_or_receiver_name.toLowerCase();
				// check asset name
				asset a = getAssetById(d.asset_id);
				if (a != null && a.asset_name != null && a.asset_name.toLowerCase().contains(key)) {
					result.add(d);
					continue;
				}
				// check receiver name
				receiver r = getReceiverById(d.receiver_id);
				if (r != null) {
					String fname = r.fname != null ? r.fname.toLowerCase() : "";
					String lname = r.lname != null ? r.lname.toLowerCase() : "";
					if (fname.contains(key) || lname.contains(key) || (r.email != null && r.email.toLowerCase().equals(key))) {
						result.add(d);
					}
				}
			}
		}
		return result;
	}

	public ArrayList<disposal> search_disposal(int disposal_id, String asset_name) {
		ArrayList<disposal> result = new ArrayList<>();
		for (disposal dis : disposals_list) {
			if (dis.disposal_id == disposal_id && disposal_id > 0) {
				result.add(dis);
			} else if (asset_name != null && !asset_name.isEmpty()) {
				asset a = getAssetById(dis.asset_id);
				if (a != null && a.asset_name != null && a.asset_name.toLowerCase().contains(asset_name.toLowerCase())) {
					result.add(dis);
				}
			}
		}
		return result;
	}

	// --- Helper getters ---
	private asset getAssetById(int id) {
		for (asset a : asset_list) {
			if (a.asset_id == id) return a;
		}
		// fallback: try to construct one (may hit DB)
		try {
			return new asset(id);
		} catch (Exception e) {
			return null;
		}
	}

	private receiver getReceiverById(int id) {
		for (receiver r : receivers_list) {
			if (r.receiver_id == id) return r;
		}
		try {
			return new receiver(id);
		} catch (Exception e) {
			return null;
		}
	}

	private liquidation getLiquidationById(int id) {
		for (liquidation l : liquidations_list) {
			if (l.liquidation_id == id) return l;
		}
		try {
			return new liquidation(id);
		} catch (Exception e) {
			return null;
		}
	}

	private payment getPaymentById(int id) {
		for (payment p : payment_list) {
			if (p.payment_id == id) return p;
		}
		try {
			return new payment(id);
		} catch (Exception e) {
			return null;
		}
	}

	private account getAccountById(int id) {
		for (account a : account_list) {
			if (a.id == id) return a;
		}
		try {
			return new account(id);
		} catch (Exception e) {
			return null;
		}
	}

	private building getBuildingById(int id) {
		for (building b : buildings_list) {
			if (b.building_id == id) return b;
		}
		try {
			return new building(id);
		} catch (Exception e) {
			return null;
		}
	}

	/**
	 * Helper to return the appropriate sort option labels for a given log/panel name.
	 * Accepts case-insensitive logType values such as "Acquisition", "Transfer",
	 * "Distribution", "Payment", "Disposal", "Asset", "Account", "Building", etc.
	 * Falls back to the generic sortby array when no dedicated options exist.
	 */
	public String[] getSortOptions(String logType) {
		if (logType == null) return sortby;
		switch (logType.trim().toLowerCase()) {
			case "acquisition":
			case "acquisitions":
				return acquisitionSortBy;
			case "transfer":
			case "transfers":
				return transferSortBy;
			case "distribution":
			case "distributions":
				return distributionSortBy;
			case "payment":
			case "payments":
				return paymentSortBy;
			case "disposal":
			case "disposals":
				return disposalSortBy;
			case "liquidation":
			case "liquidations":
				return liquidationSortBy;
			case "asset":
			case "assets":
				return assetSortBy;
			case "account":
			case "accounts":
				return accountSortBy;
			case "building":
			case "buildings":
				return buildingSortBy;
			case "receiver":
			case "receivers":
				return receiverSortBy;
			default:
				return sortby;
		}
	}

	// --- status/type accessors for UI convenience ---
	public String[] getAssetStatuses() {
		return asset.status;
	}

	public String[] getBuildingTypes() {
		return building.type;
	}

	public String[] getLiquidationStatuses() {
		return liquidation.status;
	}

	// --- Payment search & sort helpers ---
	public ArrayList<payment> search_payment(int payment_id, String keyword) {
		ArrayList<payment> result = new ArrayList<>();
		for (payment p : payment_list) {
			if (payment_id > 0 && p.payment_id == payment_id) {
				result.add(p);
			} else if (keyword != null && !keyword.isEmpty()) {
				String k = keyword.toLowerCase();
				// check receiver
				receiver r = getReceiverById(p.receiver_id);
				if (r != null) {
					String fname = r.fname != null ? r.fname.toLowerCase() : "";
					String lname = r.lname != null ? r.lname.toLowerCase() : "";
					if (fname.contains(k) || lname.contains(k) || (r.email != null && r.email.toLowerCase().contains(k))) {
						result.add(p);
						continue;
					}
				}
				// check liquidation -> asset name
				liquidation l = getLiquidationById(p.liquidation_id);
				if (l != null && l.asset_info != null && l.asset_info.asset_name != null && l.asset_info.asset_name.toLowerCase().contains(k)) {
					result.add(p);
					continue;
				}
			}
		}
		return result;
	}

	public ArrayList<payment> sort_payment_log(int log_type, String sort_by) {
		ArrayList<payment> result = new ArrayList<>();
		result.addAll(payment_list);

		if (sort_by == null) return result;

		switch (sort_by) {
			case "ID - Ascending":
				Collections.sort(result, Comparator.comparingInt(p -> p.payment_id));
				break;
			case "ID - Descending":
				Collections.sort(result, Comparator.comparingInt((payment p) -> p.payment_id).reversed());
				break;
			case "Asset Name - Ascending":
				Collections.sort(result, Comparator.comparing(p -> {
					try {
						var l = getLiquidationById(p.liquidation_id);
						return l != null && l.asset_info != null && l.asset_info.asset_name != null ? l.asset_info.asset_name.toLowerCase() : "";
					} catch (Exception e) {
						return "";
					}
				}));
				break;
			case "Asset Name - Descending":
				Collections.sort(result, Comparator.comparing((payment p) -> {
					try {
						var l = getLiquidationById(p.liquidation_id);
						return l != null && l.asset_info != null && l.asset_info.asset_name != null ? l.asset_info.asset_name.toLowerCase() : "";
					} catch (Exception e) {
						return "";
					}
				}).reversed());
				break;
			case "Creation Date - Ascending":
				Collections.sort(result, Comparator.comparing(p -> p.payment_date));
				break;
			case "Creation Date - Descending":
				Collections.sort(result, Comparator.comparing((payment p) -> p.payment_date).reversed());
				break;
			case "Receiver Name - Ascending":
				Collections.sort(result, Comparator.comparing(p -> {
					try {
						var r = getReceiverById(p.receiver_id);
						return r != null && r.fname != null ? r.fname.toLowerCase() : "";
					} catch (Exception e) {
						return "";
					}
				}));
				break;
			case "Receiver Name - Descending":
				Collections.sort(result, Comparator.comparing((payment p) -> {
					try {
						var r = getReceiverById(p.receiver_id);
						return r != null && r.fname != null ? r.fname.toLowerCase() : "";
					} catch (Exception e) {
						return "";
					}
				}).reversed());
				break;
			case "Quantity - Ascending":
				Collections.sort(result, Comparator.comparingInt(p -> p.payment_quantity));
				break;
			case "Quantity - Descending":
				Collections.sort(result, Comparator.comparingInt((payment p) -> p.payment_quantity).reversed());
				break;
			default:
				break;
		}

		return result;
	}

	


	
	
	
	
}
