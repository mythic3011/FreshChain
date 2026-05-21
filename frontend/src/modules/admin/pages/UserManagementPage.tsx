import { Button, Group, Modal, PasswordInput, Select, Stack, TextInput } from "@mantine/core";
import { useDisclosure } from "@mantine/hooks";
import { ManagementActionCard } from "@app/ui/management/ManagementActionCard";
import { IdNameCell } from "@app/ui/IdNameCell";
import type { AdminManagementActionRequest, ShopItem, UserItem, WarehouseItem } from "@modules/admin/api";
import { generateEntityId } from "@modules/admin/adminIds";
import { AdminDataTable } from "@modules/admin/AdminDataTable";
import { buildNamedOptions } from "@modules/admin/displayHelpers";
import { useMemo, useState } from "react";

export function UserManagementPage({
  users,
  shops,
  warehouses,
  runAction,
}: {
  users: UserItem[];
  shops: ShopItem[];
  warehouses: WarehouseItem[];
  runAction: (payload: AdminManagementActionRequest, success: string) => Promise<void>;
}) {
  const [createOpen, createHandlers] = useDisclosure(false);
  const [editOpen, editHandlers] = useDisclosure(false);
  const [deleteOpen, deleteHandlers] = useDisclosure(false);

  const [selectedUserId, setSelectedUserId] = useState<string | null>(null);
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [role, setRole] = useState<string | null>("Admin");
  const [locationId, setLocationId] = useState<string | null>(null);

  const roleOptions = [
    { value: "Admin", label: "Admin" },
    { value: "StoreStaff", label: "StoreStaff" },
    { value: "WarehouseStaff", label: "WarehouseStaff" },
  ];
  const userOptions = useMemo(
    () => users.map((it) => ({
      value: it.userId,
      label: `${it.username} (${it.role}) · ${it.userId}`,
    })),
    [users]
  );
  const locationOptions = useMemo(() => {
    if (role === "StoreStaff") {
      return buildNamedOptions(shops, (shop) => shop.shopId, (shop) => shop.shopName);
    }
    if (role === "WarehouseStaff") {
      return buildNamedOptions(warehouses, (warehouse) => warehouse.warehouseId, (warehouse) => warehouse.warehouseName);
    }
    return [];
  }, [role, shops, warehouses]);

  function hydrateFromUser(userId: string | null) {
    const selected = users.find((it) => it.userId === userId);
    setUsername(selected?.username ?? "");
    setPassword("");
    setRole(selected?.role ?? "Admin");
    if (selected?.role === "StoreStaff") {
      setLocationId(selected.storeId || null);
    } else if (selected?.role === "WarehouseStaff") {
      setLocationId(selected.warehouseId || null);
    } else {
      setLocationId(null);
    }
  }

  function buildUserPayload(action: "create" | "update" | "delete"): AdminManagementActionRequest {
    const selectedRole = role ?? "Admin";
    return {
      entity: "user",
      action,
      userId: action === "create" ? generateEntityId("U", users.map((it) => it.userId)) : (selectedUserId ?? ""),
      username: username.trim(),
      password,
      role: selectedRole,
      storeId: selectedRole === "StoreStaff" ? (locationId ?? "") : "",
      warehouseId: selectedRole === "WarehouseStaff" ? (locationId ?? "") : "",
    };
  }

  async function createUser() {
    if (!username.trim() || !password || !role) return;
    if ((role === "StoreStaff" || role === "WarehouseStaff") && !locationId) return;
    const payload = buildUserPayload("create");
    await runAction(payload, `User created (${payload.userId}).`);
    createHandlers.close();
  }

  async function updateUser() {
    if (!selectedUserId || !username.trim() || !role) return;
    if ((role === "StoreStaff" || role === "WarehouseStaff") && !locationId) return;
    await runAction(buildUserPayload("update"), "User updated.");
    editHandlers.close();
  }

  async function deleteUser() {
    if (!selectedUserId) return;
    await runAction({ entity: "user", action: "delete", userId: selectedUserId }, "User deleted.");
    deleteHandlers.close();
    setSelectedUserId(null);
  }

  return (
    <Stack gap="md">
      <ManagementActionCard title="User Management" description="Create, edit, and delete users using guided dialogs.">
        <Group>
          <Button onClick={createHandlers.open}>Create</Button>
          <Button variant="light" onClick={editHandlers.open}>Edit</Button>
          <Button color="red" variant="light" onClick={deleteHandlers.open}>Delete</Button>
        </Group>
      </ManagementActionCard>

      <AdminDataTable
        headers={["User", "Role", "Assignment", "City", "Country"]}
        searchPlaceholder="Search users, roles, or assignments..."
        rows={users.map((it) => {
          const assignmentEntity = it.role === "StoreStaff"
            ? {
              id: it.storeId,
              name: it.shopName,
              type: "shop",
              city: it.cityName,
              country: it.countryName,
            }
            : it.role === "WarehouseStaff"
              ? {
                id: it.warehouseId,
                name: it.warehouseName,
                type: "warehouse",
                city: it.cityName,
                country: it.countryName,
              }
              : null;

          return {
            cells: [
              <IdNameCell
                entity={{
                  id: it.userId,
                  name: it.username,
                  type: "user",
                }}
              />,
              it.role,
              <IdNameCell entity={assignmentEntity} emptyLabel="Not assigned" />,
              it.cityName || "N/A",
              it.countryName || "N/A",
            ],
            searchText: `${it.userId} ${it.username} ${it.role} ${it.storeId} ${it.warehouseId} ${it.shopName} ${it.warehouseName} ${it.cityName} ${it.countryName}`,
          };
        })}
      />

      <Modal opened={createOpen} onClose={createHandlers.close} title="Create User" centered>
        <Stack>
          <TextInput label="Username" value={username} onChange={(e) => setUsername(e.currentTarget.value)} />
          <PasswordInput label="Password" value={password} onChange={(e) => setPassword(e.currentTarget.value)} />
          <Select label="Role" data={roleOptions} value={role} onChange={(value) => {
            setRole(value);
            setLocationId(null);
          }} />
          {(role === "StoreStaff" || role === "WarehouseStaff") ? (
            <Select label={role === "StoreStaff" ? "Shop" : "Warehouse"} searchable data={locationOptions} value={locationId} onChange={setLocationId} />
          ) : null}
          <Group justify="flex-end"><Button onClick={() => void createUser()}>Create</Button></Group>
        </Stack>
      </Modal>

      <Modal opened={editOpen} onClose={editHandlers.close} title="Edit User" centered>
        <Stack>
          <Select label="User" searchable data={userOptions} value={selectedUserId} onChange={(value) => {
            setSelectedUserId(value);
            hydrateFromUser(value);
          }} />
          <TextInput label="Username" value={username} onChange={(e) => setUsername(e.currentTarget.value)} />
          <PasswordInput label="Password (leave empty to keep current)" value={password} onChange={(e) => setPassword(e.currentTarget.value)} />
          <Select label="Role" data={roleOptions} value={role} onChange={(value) => {
            setRole(value);
            setLocationId(null);
          }} />
          {(role === "StoreStaff" || role === "WarehouseStaff") ? (
            <Select label={role === "StoreStaff" ? "Shop" : "Warehouse"} searchable data={locationOptions} value={locationId} onChange={setLocationId} />
          ) : null}
          <Group justify="flex-end"><Button onClick={() => void updateUser()}>Update</Button></Group>
        </Stack>
      </Modal>

      <Modal opened={deleteOpen} onClose={deleteHandlers.close} title="Delete User" centered>
        <Stack>
          <Select label="User" searchable data={userOptions} value={selectedUserId} onChange={setSelectedUserId} />
          <Group justify="flex-end"><Button color="red" onClick={() => void deleteUser()}>Delete</Button></Group>
        </Stack>
      </Modal>
    </Stack>
  );
}
