import os
from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor

def generate_pptx():
    prs = Presentation()
    
    # Title Slide
    title_slide_layout = prs.slide_layouts[0]
    slide = prs.slides.add_slide(title_slide_layout)
    title = slide.shapes.title
    subtitle = slide.placeholders[1]
    title.text = "2025.5–2026.5 中国 AI 助残赛道全景与机会报告"
    subtitle.text = "当前 AI 助残机会窗口与最容易出爆款的方向：端侧多模态大模型结合低成本穿戴硬件，解决视听障高频出行与沟通刚需。\n\n作者：互联网+助残产品专家"
    
    # Task 2 Slide
    bullet_slide_layout = prs.slide_layouts[1]
    slide = prs.slides.add_slide(bullet_slide_layout)
    shapes = slide.shapes
    title_shape = shapes.title
    body_shape = shapes.placeholders[1]
    
    title_shape.text = "任务 2：共性级双清单 TOP5"
    tf = body_shape.text_frame
    tf.text = "✅ 优点 TOP5："
    p = tf.add_paragraph()
    p.text = "● 1. 大模型能力显著提升交互自然度"
    p.font.color.rgb = RGBColor(34, 139, 34)
    p = tf.add_paragraph()
    p.text = "● 2. 具备顶尖高校或大厂背书"
    p.font.color.rgb = RGBColor(34, 139, 34)
    p = tf.add_paragraph()
    p.text = "● 3. 解决垂直细分场景痛点"
    p.font.color.rgb = RGBColor(34, 139, 34)
    
    p = tf.add_paragraph()
    p.text = "❌ 缺点 TOP5："
    p.font.color.rgb = RGBColor(0, 0, 0)
    p = tf.add_paragraph()
    p.text = "● 1. 硬件研发及量产成本极高"
    p.font.color.rgb = RGBColor(220, 20, 60)
    p = tf.add_paragraph()
    p.text = "● 2. C端用户购买力普遍不足"
    p.font.color.rgb = RGBColor(220, 20, 60)
    p = tf.add_paragraph()
    p.text = "● 3. 缺乏权威医疗器械认证"
    p.font.color.rgb = RGBColor(220, 20, 60)
    
    # Task 4 Slide
    slide = prs.slides.add_slide(bullet_slide_layout)
    shapes = slide.shapes
    title_shape = shapes.title
    body_shape = shapes.placeholders[1]
    
    title_shape.text = "任务 4：创新模式展示"
    tf = body_shape.text_frame
    tf.text = "三轴创新库核心亮点："
    p = tf.add_paragraph()
    p.text = "1. 技术创新：端侧YOLOv8结合毫米波雷达实现无网极速避障。"
    p = tf.add_paragraph()
    p.text = "2. 产品体验：视觉焦点跟随AR字幕，无障碍UI深度解析注入。"
    p = tf.add_paragraph()
    p.text = "3. 商业模式：残联集采+公益配捐+硬件押金租赁，打破C端销售死局。"
    
    prs.save("F:\\java\\2\\docs\\Report_Presentation.pptx")

if __name__ == "__main__":
    generate_pptx()
