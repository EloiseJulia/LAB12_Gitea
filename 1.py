#!/usr/bin/env python3
import os

def merge_files(source_dir, output_file):
    """
    合并指定目录及其子目录中的所有文件到一个文件中
    
    Args:
        source_dir (str): 源目录路径
        output_file (str): 输出文件路径
    """
    
    # 检查源目录是否存在
    if not os.path.exists(source_dir):
        print(f"错误: 目录 '{source_dir}' 不存在")
        return
    
    # 获取源目录的绝对路径
    source_dir = os.path.abspath(source_dir)
    
    print(f"正在合并目录: {source_dir}")
    print(f"输出文件: {output_file}")
    
    file_count = 0
    total_size = 0
    
    try:
        with open(output_file, 'w', encoding='utf-8') as outfile:
            # 遍历目录树
            for root, dirs, files in os.walk(source_dir):
                for file in files:
                    file_path = os.path.join(root, file)
                    
                    # 跳过输出文件本身（如果它在同一目录中）
                    if os.path.abspath(file_path) == os.path.abspath(output_file):
                        continue
                    
                    try:
                        # 获取文件相对路径
                        rel_path = os.path.relpath(file_path, source_dir)
                        
                        # 写入分隔符和文件信息
                        outfile.write(f"\n{'='*80}\n")
                        outfile.write(f"文件: {rel_path}\n")
                        outfile.write(f"路径: {file_path}\n")
                        outfile.write(f"{'='*80}\n\n")
                        
                        # 读取并写入文件内容
                        with open(file_path, 'r', encoding='utf-8') as infile:
                            content = infile.read()
                            outfile.write(content)
                        
                        # 如果不是最后一行，添加换行
                        outfile.write("\n")
                        
                        file_size = os.path.getsize(file_path)
                        total_size += file_size
                        file_count += 1
                        
                        print(f"已合并: {rel_path} ({file_size} 字节)")
                        
                    except UnicodeDecodeError:
                        # 如果是二进制文件，跳过或以其他方式处理
                        print(f"警告: 跳过二进制文件 {rel_path}")
                    except Exception as e:
                        print(f"警告: 处理文件 {rel_path} 时出错: {str(e)}")
        
        print(f"\n完成!")
        print(f"总共合并了 {file_count} 个文件")
        print(f"总大小: {total_size} 字节")
        print(f"输出文件: {output_file}")
        
    except Exception as e:
        print(f"错误: 写入输出文件时出错: {str(e)}")

if __name__ == "__main__":
    # 设置路径
    source_directory = "/home/alex/lab12-2/lab12_-gitea/movie-api"
    output_file_path = "/home/alex/lab12-2/lab12_-gitea/merged_output.txt"
    
    # 你也可以通过命令行参数指定路径
    import sys
    if len(sys.argv) >= 2:
        source_directory = sys.argv[1]
    if len(sys.argv) >= 3:
        output_file_path = sys.argv[2]
    
    merge_files(source_directory, output_file_path)