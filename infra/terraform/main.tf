resource "azurerm_resource_group" "fitness" {
  name     = "rg-fitness"
  location = var.location
}

module "network" {
  source = "./modules/network"

  resource_group_name      = azurerm_resource_group.fitness.name
  location                 = azurerm_resource_group.fitness.location
  vnet_address_space       = var.vnet_address_space
  subnet_address_prefixes  = var.subnet_address_prefixes
}

module "security" {
  source = "./modules/security"

  resource_group_name = azurerm_resource_group.fitness.name
  location            = azurerm_resource_group.fitness.location
  subnet_id           = module.network.subnet_id
  admin_cidr          = var.admin_cidr
}

module "vm" {
  source = "./modules/vm"

  resource_group_name = azurerm_resource_group.fitness.name
  location            = azurerm_resource_group.fitness.location
  subnet_id           = module.network.subnet_id
  public_ip_id        = module.network.public_ip_id
  vm_size             = var.vm_size
  ssh_public_key      = file(pathexpand(var.ssh_public_key_path))
}
