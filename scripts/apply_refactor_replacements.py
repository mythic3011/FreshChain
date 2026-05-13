#!/usr/bin/env python3
import os
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
WEBAPP = REPO_ROOT / 'src' / 'main' / 'webapp'

# mapping from old filename -> new relative path under webapp
MAPPING = {
    'WarehouseStaffMain.jsp': 'warehouse/WarehouseStaffMain.jsp',
    'warehouseManagement.jsp': 'warehouse/warehouseManagement.jsp',
    'addWarehouse.jsp': 'warehouse/addWarehouse.jsp',
    'editWarehouse.jsp': 'warehouse/editWarehouse.jsp',
    'WarehouseDelivery.jsp': 'delivery/WarehouseDelivery.jsp',
    'ViewDeliveries.jsp': 'delivery/ViewDeliveries.jsp',
    'addCountry.jsp': 'admin/addCountry.jsp',
    'editCountry.jsp': 'admin/editCountry.jsp',
    'countryManagement.jsp': 'admin/countryManagement.jsp',
    'addCity.jsp': 'admin/addCity.jsp',
    'editCity.jsp': 'admin/editCity.jsp',
    'cityManagement.jsp': 'admin/cityManagement.jsp',
    'addUser.jsp': 'admin/addUser.jsp',
    'editUser.jsp': 'admin/editUser.jsp',
    'userManagement.jsp': 'admin/userManagement.jsp',
    'adminFruit.jsp': 'admin/adminFruit.jsp',
    'AdminMain.jsp': 'admin/AdminMain.jsp',
    'addShop.jsp': 'store/addShop.jsp',
    'editShop.jsp': 'store/editShop.jsp',
    'shopManagement.jsp': 'store/shopManagement.jsp',
    'StoreStaffMain.jsp': 'store/StoreStaffMain.jsp',
    'storeStock.jsp': 'store/storeStock.jsp',
    'viewOtherShopStocks.jsp': 'store/viewOtherShopStocks.jsp',
    'createReservation.jsp': 'requests/createReservation.jsp',
    'viewReservation.jsp': 'requests/viewReservation.jsp',
    'manageBorrowRequests.jsp': 'requests/manageBorrowRequests.jsp',
    'borrowFruit.jsp': 'requests/borrowFruit.jsp',
    'reserveNeeds.jsp': 'reports/reserveNeeds.jsp',
    'consumptionReport.jsp': 'reports/consumptionReport.jsp',
    'report.jsp': 'reports/report.jsp',
    'testReserveReport.jsp': 'reports/testReserveReport.jsp',
    'dev_navigation.jsp': 'common/dev_navigation.jsp',
    'login.jsp': 'auth/login.jsp',
    'main.jsp': 'pages/main.jsp'
}

# file extensions to process
EXTS = ['.jsp', '.java', '.xml', '.js']

# directories to exclude from scanning (the newly created grouped folders)
EXCLUDE_DIRS = {
    str(WEBAPP / 'admin'),
    str(WEBAPP / 'store'),
    str(WEBAPP / 'warehouse'),
    str(WEBAPP / 'delivery'),
    str(WEBAPP / 'requests'),
    str(WEBAPP / 'reports'),
    str(WEBAPP / 'auth'),
    str(WEBAPP / 'pages'),
    str(WEBAPP / 'common'),
}

changed_files = []

for root, dirs, files in os.walk(REPO_ROOT):
    # skip .git, target, node_modules
    if any(p in root for p in ['.git', os.sep + 'target', os.sep + 'node_modules']):
        continue
    # skip excluded webapp subdirs
    skip = False
    for ex in EXCLUDE_DIRS:
        if root.startswith(ex):
            skip = True
            break
    if skip:
        continue

    for f in files:
        path = Path(root) / f
        if path.suffix not in EXTS:
            continue
        try:
            text = path.read_text(encoding='utf-8')
        except Exception:
            try:
                text = path.read_text(encoding='latin-1')
            except Exception:
                continue
        new_text = text
        for old, new_rel in MAPPING.items():
            # replace occurrences of plain filename
            if old in new_text:
                new_text = new_text.replace(old, new_rel)
            # replace leading slash variants
            if '/' + old in new_text:
                new_text = new_text.replace('/' + old, '/' + new_rel)
        if new_text != text:
            path.write_text(new_text, encoding='utf-8')
            changed_files.append(str(path.relative_to(REPO_ROOT)))

print('Replacements applied to', len(changed_files), 'files')
for p in changed_files:
    print(p)

# summary: write a file listing changes
summary = REPO_ROOT / 'webapp-refactor-applied.txt'
summary.write_text('\n'.join(changed_files), encoding='utf-8')
print('Summary written to', summary)
