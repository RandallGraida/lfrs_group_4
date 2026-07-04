variable "tenancy_ocid" {
  description = "Oracle Cloud tenancy OCID."
  type        = string
  sensitive   = true
}

variable "user_ocid" {
  description = "Oracle Cloud user OCID for Terraform."
  type        = string
  sensitive   = true
}

variable "fingerprint" {
  description = "API signing key fingerprint."
  type        = string
  sensitive   = true
}

variable "private_key_path" {
  description = "Path to the local OCI API private key."
  type        = string
}

variable "region" {
  description = "OCI region identifier, for example ap-singapore-1."
  type        = string
}

variable "compartment_ocid" {
  description = "Compartment OCID where LFRS infrastructure will be created."
  type        = string
}

variable "availability_domain_name" {
  description = "Optional availability domain name. Leave empty to use the first AD."
  type        = string
  default     = ""
}

variable "project_name" {
  description = "Prefix used for OCI display names."
  type        = string
  default     = "lfrs"
}

variable "ssh_public_key" {
  description = "Public SSH key authorized for the ubuntu user."
  type        = string
}

variable "ssh_allowed_cidr_blocks" {
  description = "CIDR blocks allowed to SSH to the VM."
  type        = list(string)
}

variable "kubernetes_api_allowed_cidr_blocks" {
  description = "CIDR blocks allowed to reach the K3s API server on 6443."
  type        = list(string)
  default     = []
}

variable "instance_shape" {
  description = "Always Free ARM shape."
  type        = string
  default     = "VM.Standard.A1.Flex"
}

variable "instance_ocpus" {
  description = "OCPU count for the ARM VM."
  type        = number
  default     = 2
}

variable "instance_memory_gbs" {
  description = "Memory in GB for the ARM VM."
  type        = number
  default     = 12
}

variable "boot_volume_size_gbs" {
  description = "Boot volume size in GB."
  type        = number
  default     = 100
}

variable "ubuntu_version" {
  description = "Canonical Ubuntu image version to select from OCI images."
  type        = string
  default     = "22.04"
}

variable "vcn_cidr_block" {
  description = "VCN CIDR block."
  type        = string
  default     = "10.40.0.0/16"
}

variable "public_subnet_cidr_block" {
  description = "Public subnet CIDR block."
  type        = string
  default     = "10.40.10.0/24"
}
