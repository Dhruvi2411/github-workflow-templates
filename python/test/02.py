
def check_servers(servers):

    high_cpu_count = 0

    for server in servers:

        name = server["name"]
        cpu = server["cpu"]

        print(f"Server: {name}")
        print(f"CPU Usage: {cpu}%")

        if cpu > 80:
            print("Status: HIGH CPU")
            high_cpu_count += 1

        else:
            print("Status: NORMAL")


    print(f"Total servers with high CPU: {high_cpu_count}")


servers = [
    {"name": "server1", "cpu": 45},
    {"name": "server2", "cpu": 90},
    {"name": "server3", "cpu": 70},
    {"name": "server4", "cpu": 95}
]

check_servers(servers)
