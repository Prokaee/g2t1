### First Setup

This guide will walk you through the necessary steps to set up **GrooveTrail** in your environment.

Ensure that **Docker** and **Docker Compose** are installed on your system.

## 1. Linux (Systemd Distros)

This is a guide for Linux users (Fedora, Ubuntu, Arch, RedHat, CentOS, OpenSUSE). Follow these steps:

### 1.1 Install Docker and Docker Compose

Install Docker and Docker Compose using your package manager or your preferred method. After installation, enable and start the Docker service with the following command:

```bash
sudo systemctl enable docker && sudo systemctl start docker
```

This command starts the Docker service on your system.

### 1.2 Install PostgreSQL 17 and pgAdmin4 (Optional)

Ensure PostgreSQL 17 is installed. Check your distribution’s documentation for installation instructions.

> **Note**: pgAdmin4 is optional and serves as a database user interface. If you wish to visualize the **GrooveTrail** database, refer to **Section 3**.

### 1.3 Build the Project

Before proceeding with the build, make sure you have completed all steps in the `ip-config.md` file.

To upload songs it's also neccessary to execute the `mp3-file-setup.sh` script:

```bash
.../g2t1/project-setup$ bash mp3-file-setup.sh
```

To build the project, navigate to the root directory of the project. The root directory contains the `docker-compose.yml` file. Once in the root directory, use the following command to build and start GrooveTrail:

```bash
sudo docker-compose up --build
```

During the build process, a database named **groovetraildb** will be created. The database will be owned by the user **groovetrailuser**, and the password for the user will be **passwd**.

After the webapp started you will be able to open it up by typing your ip-address into the browser with port 3000. You can login using the user: admin with password: passwd

> IMPORTANT: Read section 3. Before you start setting up your environment in the groovetrail-webapp. This section is important to perform if you need a quick way to get you started, but cannot be done if you did some setup already. Read 3. carefully and figure out if that is what you want.

## 2. Visualize your Database Using pgAdmin4

To visualize the database, follow these steps in pgAdmin4:

1. Create a new server with an **arbitrary name**.
2. Set the **host** to **localhost** and **port** to **5433**.
3. Under **Maintenance Database**, set it to **groovetraildb**.
4. Set the **username** to **groovetrailuser** and the **password** to **passwd**.


## 3. More Data to get you started

For your first setup you might notice that there is no data in the webapp and there is only one user too. You can therefore use the data.sql in /project-setup to load some data into your database. After doing this you HAVE to run the schema.sql in project-setup as well to avoid collisions with the synthetically created data.
The easiest way to do this is by using pgadmin4 and using the query tool, where you can import a .sql file and run it. You can safely do this during runtime. But make sure to only connect to the server (explained in section 2) AFTER you started the backend.
