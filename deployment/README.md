# Setup the server env

1. Install dependencies (Docker, Doppler CLI)
    ```bash
    apt install psmisc -y

    apt install apt-transport-https ca-certificates curl software-properties-common -y
    curl -fsSL https://download.docker.com/linux/debian/gpg | apt-key add -
    add-apt-repository "deb [arch=amd64] https://download.docker.com/linux/debian $(lsb_release -cs) stable"
    apt update
    apt install docker-ce -y
    systemctl enable docker
    systemctl start docker

    mkdir -p /opt/doc-audit-app
    cd /opt/doc-audit-app
    ```
2. Login to Docker and Doppler, then set up Doppler project and secrets
    ```bash
    docker login

    doppler login

    doppler setup
    ```

## TODO
Create a single script to automate this.