output "private_ip" {
  description = "Private IP address for the Compose VM."
  value       = module.gcp_vm.private_ip
}

output "ssh_command" {
  description = "SSH command for the default Ubuntu image user through IAP."
  value       = module.gcp_vm.ssh_command
}

output "ansible_inventory" {
  description = "Inventory content for devops/ansible/inventory.ini."
  value       = module.gcp_vm.ansible_inventory
}

output "network_name" {
  description = "Created VPC network name."
  value       = module.gcp_vm.network_name
}

output "subnetwork_name" {
  description = "Created subnet name."
  value       = module.gcp_vm.subnetwork_name
}
