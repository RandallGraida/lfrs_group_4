variable "project_id" {
  description = "Google Cloud project ID."
  type        = string
}

variable "project_name" {
  description = "Prefix used for resource names and labels."
  type        = string
  default     = "lfrs"
}

variable "region" {
  description = "Google Cloud region for the Compose VM."
  type        = string
  default     = "us-central1"

  validation {
    condition     = contains(["us-central1", "us-west1", "us-east1"], var.region)
    error_message = "region must stay within the GCP free-tier regions: us-central1, us-west1, or us-east1."
  }
}

variable "zone" {
  description = "Google Cloud zone for the Compose VM."
  type        = string
  default     = "us-central1-a"

  validation {
    condition     = startswith(var.zone, "${var.region}-")
    error_message = "zone must belong to the selected region."
  }
}

variable "network_name" {
  description = "VPC network name for the private Compose VM."
  type        = string
  default     = "lfrs-vpc"
}

variable "subnetwork_name" {
  description = "Subnet name for the private Compose VM."
  type        = string
  default     = "lfrs-private-subnet"
}

variable "private_subnet_cidr_block" {
  description = "Subnet CIDR block for the private Compose VM."
  type        = string
  default     = "10.40.10.0/24"
}

variable "instance_name" {
  description = "Compute Engine instance name. Keep the legacy default when migrating an existing VM to avoid replacement."
  type        = string
  default     = "lfrs-k3s"
}

variable "instance_network_tag" {
  description = "Network tag attached to the VM for SSH firewall targeting."
  type        = string
  default     = "lfrs-k3s"
}

variable "ssh_username" {
  description = "Operating system user used for SSH and Ansible."
  type        = string
  default     = "ubuntu"
}

variable "ssh_public_key" {
  description = "Public SSH key string without the username prefix."
  type        = string

  validation {
    condition     = length(trimspace(var.ssh_public_key)) > 0
    error_message = "ssh_public_key must not be empty."
  }
}

variable "machine_type" {
  description = "Compute Engine machine type locked to the free-tier profile."
  type        = string
  default     = "e2-micro"

  validation {
    condition     = var.machine_type == "e2-micro"
    error_message = "machine_type is locked to e2-micro for the free-tier GCP profile."
  }
}

variable "boot_disk_type" {
  description = "Boot disk type locked to the free-tier profile."
  type        = string
  default     = "pd-standard"

  validation {
    condition     = var.boot_disk_type == "pd-standard"
    error_message = "boot_disk_type is locked to pd-standard for the free-tier GCP profile."
  }
}

variable "boot_disk_size_gb" {
  description = "Boot disk size locked to the free-tier profile."
  type        = number
  default     = 30

  validation {
    condition     = var.boot_disk_size_gb == 30
    error_message = "boot_disk_size_gb is locked to 30 GB for the free-tier GCP profile."
  }
}

variable "ubuntu_image_project" {
  description = "Image project that publishes the Ubuntu family."
  type        = string
  default     = "ubuntu-os-cloud"
}

variable "ubuntu_image_family" {
  description = "Ubuntu image family."
  type        = string
  default     = "ubuntu-2204-lts"
}
