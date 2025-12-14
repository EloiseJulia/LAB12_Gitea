import os

ROOT_DIR = "/home/alex/lab12-2/lab12_-gitea"
OUTPUT_FILE = "all_files_content.txt"

def collect_files_content(root_dir, output_file):
    with open(output_file, "w", encoding="utf-8") as out:
        for root, dirs, files in os.walk(root_dir):
            for file in files:
                file_path = os.path.join(root, file)
                out.write("=" * 100 + "\n")
                out.write(f"FILE: {file_path}\n")
                out.write("-" * 100 + "\n")
                try:
                    with open(file_path, "r", encoding="utf-8", errors="ignore") as f:
                        out.write(f.read())
                except Exception as e:
                    out.write(f"[无法读取该文件: {e}]\n")
                out.write("\n\n")

if __name__ == "__main__":
    collect_files_content(ROOT_DIR, OUTPUT_FILE)
    print(f"所有文件内容已生成到: {OUTPUT_FILE}")
