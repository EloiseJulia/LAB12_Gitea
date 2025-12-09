#!/usr/bin/env python3
# -*- coding: utf-8 -*-

import os
import argparse
from datetime import datetime

def collect_files(directory, output_file, ignore_dirs=None, ignore_extensions=None):
    """
    将 directory 下所有文件内容合并到 output_file 中
    """
    if ignore_dirs is None:
        ignore_dirs = {'.git', '__pycache__', '.venv', 'venv', 'node_modules'}
    if ignore_extensions is None:
        # 默认忽略二进制文件和一些常见不需要合并的类型
        ignore_extensions = {
            '.png', '.jpg', '.jpeg', '.gif', '.bmp', '.ico',
            '.mp3', '.mp4', '.avi', '.zip', '.tar', '.gz', '.rar',
            '.pyc', '.pyo', '.pyd', '.so', '.dll', '.exe', '.bin', '.db'
        }

    directory = os.path.abspath(directory)

    with open(output_file, 'w', encoding='utf-8') as outfile:
        # 写入头部信息
        outfile.write(f"# 文件合并时间: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}\n")
        outfile.write(f"# 源目录: {directory}\n")
        outfile.write("#" + "="*80 + "\n\n")

        # 按文件名排序，保证每次运行结果一致
        file_list = []
        for root, dirs, files in os.walk(directory):
            # 过滤忽略的目录
            dirs[:] = [d for d in dirs if d not in ignore_dirs]

            for file in files:
                file_path = os.path.join(root, file)
                rel_path = os.path.relpath(file_path, directory)
                ext = os.path.splitext(file)[1].lower()

                if ext in ignore_extensions:
                    continue

                file_list.append((rel_path, file_path))

        # 按相对路径排序
        file_list.sort(key=lambda x: x[0])

        for rel_path, full_path in file_list:
            outfile.write(f"### 文件: {rel_path}\n")
            outfile.write(f"# 路径: {full_path}\n")
            outfile.write("```\n")
            try:
                with open(full_path, 'r', encoding='utf-8') as f:
                    content = f.read()
                outfile.write(content)
                if not content.endswith('\n'):
                    outfile.write('\n')
            except UnicodeDecodeError:
                # 如果不是文本文件，记录一下跳过
                outfile.write(f"[警告: 文件无法以 utf-8 解码，已跳过内容]\n")
            except Exception as e:
                outfile.write(f"[错误: 读取失败 {e}]\n")
            outfile.write("```\n\n")

    print(f"合并完成！共处理 {len(file_list)} 个文件，结果保存在: {output_file}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="把整个项目目录的文件合并成一个大文件")
    parser.add_argument(
        '-d', '--directory',
        default='/home/alex/lab12-2/lab12_-gitea/movie-api',
        help='要合并的目录（默认是 movie-api 项目目录）'
    )
    parser.add_argument(
        '-o', '--output',
        default='movie-api_all_in_one.txt',
        help='输出文件名（默认 movie-api_all_in_one.txt）'
    )

    args = parser.parse_args()

    collect_files(args.directory, args.output)