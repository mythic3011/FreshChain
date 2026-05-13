#!/usr/bin/env python3
import os
import shutil
import difflib

REPO_ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..'))
WEBAPP = os.path.join(REPO_ROOT, 'src', 'main', 'webapp')
PATCH_OUT = os.path.join(REPO_ROOT, 'webapp-refactor.patch')
MOVES_OUT = os.path.join(REPO_ROOT, 'webapp-refactor-moves.txt')

# mapping: source filename in webapp root -> destination relative to webapp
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

# helper to read file text

def read_text(path):
    try:
        with open(path, 'r', encoding='utf-8') as f:
            return f.read()
    except Exception:
        try:
            with open(path, 'r', encoding='latin-1') as f:
                return f.read()
        except Exception:
            return None


# 1) copy source files to new destinations (create dirs)
moves = []
for src_name, dst_rel in MAPPING.items():
    src_path = os.path.join(WEBAPP, src_name)
    dst_path = os.path.join(WEBAPP, dst_rel)
    if os.path.exists(src_path):
        dst_dir = os.path.dirname(dst_path)
        os.makedirs(dst_dir, exist_ok=True)
        shutil.copy2(src_path, dst_path)
        moves.append((src_path, dst_path))

# 2) prepare replacements: occurrences of "X.jsp" and "/X.jsp" -> new rel path with and without leading slash
repl_pairs = []
for src_name, dst_rel in MAPPING.items():
    repl_pairs.append((src_name, dst_rel))
    repl_pairs.append(('/' + src_name, '/' + dst_rel))

# 3) scan repository files (under src and webapp) and produce diffs where replacements occur
files_to_scan = []
for root, dirs, files in os.walk(REPO_ROOT):
    # skip target and .git and node_modules
    if 'target' in root.split(os.sep) or '.git' in root.split(os.sep):
        continue
    for f in files:
        if f.endswith(('.jsp', '.java', '.xml', '.js', '.html', '.properties')):
            files_to_scan.append(os.path.join(root, f))

patched_files = []
with open(PATCH_OUT, 'w', encoding='utf-8') as patch_f:
    for path in files_to_scan:
        text = read_text(path)
        if text is None:
            continue
        new_text = text
        changed = False
        for old, new in repl_pairs:
            if old in new_text:
                new_text = new_text.replace(old, new)
                changed = True
        if changed and new_text != text:
            relpath = os.path.relpath(path, REPO_ROOT)
            diff = difflib.unified_diff(
                text.splitlines(keepends=True),
                new_text.splitlines(keepends=True),
                fromfile=relpath,
                tofile=relpath + '.modified',
            )
            patch_f.writelines(diff)
            patched_files.append(relpath)

# write moves summary
with open(MOVES_OUT, 'w', encoding='utf-8') as m:
    for s, d in moves:
        m.write(f"COPY: {os.path.relpath(s, REPO_ROOT)} -> {os.path.relpath(d, REPO_ROOT)}\n")
    m.write('\n')
    m.write('Patched files (references that would change):\n')
    for p in patched_files:
        m.write(p + '\n')

print('Done')
print('Moves copied:', len(moves))
print('Files with reference changes:', len(patched_files))
print('Patch written to:', PATCH_OUT)
print('Moves list written to:', MOVES_OUT)
