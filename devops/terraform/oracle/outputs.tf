output "public_ip" {
  description = "Public IP address for the K3s VM."
  value       = oci_core_instance.k3s.public_ip
}

output "ssh_command" {
  description = "SSH command for the default Ubuntu image user."
  value       = "ssh ubuntu@${oci_core_instance.k3s.public_ip}"
}

output "ansible_inventory" {
  description = "Inventory snippet for devops/ansible/inventory.ini."
  value       = "lfrs-k3s ansible_host=${oci_core_instance.k3s.public_ip} ansible_user=ubuntu"
}

output "vcn_id" {
  description = "Created VCN OCID."
  value       = oci_core_vcn.main.id
}

output "network_security_group_id" {
  description = "K3s VM network security group OCID."
  value       = oci_core_network_security_group.k3s.id
}
