//
//  EditPetProfileView.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import SwiftUI

struct EditPetProfileView: View {
    @StateObject private var petModelView = PetModelView.shared
    @State private var isLoading = false
    @State private var errorMessage: String?
    @Environment(\.dismiss) private var dismiss
    
    var body: some View {
        VStack(spacing: 0) {
            // 头部导航
            headerView
            
            ScrollView {
                VStack(spacing: 32) {
                    // 宠物头像编辑区域
                    profilePictureSection
                    
                    // 表单输入区域
                    formSection
                    
                    // 保存按钮
                    saveButton
                }
                .padding(.horizontal, 20)
                .padding(.bottom, 40)
            }
        }
        .navigationBarHidden(true)
    }
    
    // MARK: - 头部导航
    private var headerView: some View {
        HStack {
            // 返回按钮
            Button(action: {
                dismiss()
            }) {
                ZStack {
                    RoundedRectangle(cornerRadius: 20)
                        .fill(Color.gray.opacity(0.1))
                        .frame(width: 40, height: 40)
                    
                    Image(systemName: "arrow.left")
                        .font(.system(size: 16, weight: .medium))
                        .foregroundColor(.black)
                }
            }
            
            Spacer()
            
            Text("Edit Profile")
                .font(.title2)
                .fontWeight(.bold)
                .foregroundColor(.black)
            
            Spacer()
            
            // 占位符，保持标题居中
            Circle()
                .fill(Color.clear)
                .frame(width: 40, height: 40)
        }
        .padding(.horizontal, 20)
        .padding(.vertical, 16)
        .background(Color.white)
    }
    
    // MARK: - 宠物头像编辑区域
    private var profilePictureSection: some View {
        VStack(spacing: 16) {
            ZStack {
                // 头像占位符
                Circle()
                    .fill(Color.gray.opacity(0.2))
                    .frame(width: 120, height: 120)
                
                Image(systemName: "photo")
                    .font(.system(size: 40))
                    .foregroundColor(.gray)
                
                // 编辑按钮
                VStack {
                    Spacer()
                    HStack {
                        Spacer()
                        Button(action: {
                            // 选择照片功能
                        }) {
                            ZStack {
                                RoundedRectangle(cornerRadius: 18)
                                    .fill(Color.orange)
                                    .frame(width: 36, height: 36)
                                
                                Image(systemName: "pencil")
                                    .font(.system(size: 16, weight: .medium))
                                    .foregroundColor(.white)
                            }
                        }
                        .offset(x: 8, y: 8)
                    }
                }
                .frame(width: 120, height: 120)
            }
        }
        .padding(.top, 20)
    }
    
    // MARK: - 表单输入区域
    private var formSection: some View {
        VStack(spacing: 20) {
            // 姓名输入
            FormFieldView(
                label: "Name",
                text: Binding(
                    get: { petModelView.pet.name },
                    set: { petModelView.updateName($0) }
                ),
                placeholder: "Enter pet name"
            )
            
            // 品种输入
            FormFieldView(
                label: "Breed",
                text: Binding(
                    get: { petModelView.pet.breed ?? "" },
                    set: { petModelView.updateBreed($0) }
                ),
                placeholder: "Enter breed"
            )
            
            // 生日输入
            BirthdayFieldView(
                label: "Birthday",
                text: Binding(
                    get: { petModelView.pet.birthday ?? "" },
                    set: { petModelView.updateBirthday($0) }
                ),
                placeholder: "yyyy-MM-dd"
            )
            
            // 宠物类型选择
            PetTypeSelectionView(
                selectedType: Binding(
                    get: { petModelView.pet.petType },
                    set: { petModelView.updatePetType($0) }
                )
            )
            
            // 性别选择
            GenderSelectionView(
                selectedGender: Binding(
                    get: { petModelView.pet.gender ?? DefaultMetadata.Gender.male },
                    set: { petModelView.updateGender($0) }
                )
            )
            
            // 绝育状态选择
            SterilizationSelectionView(
                isSterilized: Binding(
                    get: { petModelView.pet.isSterilized ?? false },
                    set: { petModelView.updateSterilizationStatus($0) }
                )
            )
        }
    }
    
    // MARK: - 保存按钮
    private var saveButton: some View {
        Button(action: {
            saveChanges()
        }) {
            Text("Save Changes")
                .font(.headline)
                .fontWeight(.semibold)
                .foregroundColor(.white)
                .frame(maxWidth: .infinity)
                .frame(height: 56)
                .background(Color.orange)
                .cornerRadius(28)
        }
        .padding(.top, 20)
    }
    
    // MARK: - 保存更改
    private func saveChanges() {
        Task {
            await savePetChanges()
        }
    }
    
    private func savePetChanges() async {
        isLoading = true
        errorMessage = nil
        
        do {
            // 验证宠物信息
            let validation = PetService.shared.validatePet(petModelView.pet)
            guard validation.isValid else {
                errorMessage = validation.errorMessage
                isLoading = false
                return
            }
            
            // 更新宠物信息到服务器
            let updatedPet = try await PetService.shared.updatePet(petModelView.pet)
            print("宠物信息更新成功: \(updatedPet.name)")
            
            // 返回上一页
            dismiss()
            
        } catch {
            errorMessage = error.localizedDescription
        }
        
        isLoading = false
    }
}

// MARK: - 表单字段组件
struct FormFieldView: View {
    let label: String
    @Binding var text: String
    let placeholder: String
    
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(label)
                .font(.headline)
                .fontWeight(.medium)
                .foregroundColor(.black)
            
            TextField(placeholder, text: $text)
                .font(.body)
                .padding(.horizontal, 28)
                .frame(height: 56)
                .background(
                    RoundedRectangle(cornerRadius: 28)
                        .fill(Color.gray.opacity(0.1))
                        .overlay(
                            RoundedRectangle(cornerRadius: 28)
                                .stroke(Color.gray.opacity(0.2), lineWidth: 1)
                        )
                )
        }
    }
}

// MARK: - 生日字段组件
struct BirthdayFieldView: View {
    let label: String
    @Binding var text: String
    let placeholder: String
    
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(label)
                .font(.headline)
                .fontWeight(.medium)
                .foregroundColor(.black)
            
            HStack {
                TextField(placeholder, text: $text)
                    .font(.body)
                    .padding(.horizontal, 28)
                    .frame(height: 56)
                    .background(
                        RoundedRectangle(cornerRadius: 28)
                            .fill(Color.gray.opacity(0.1))
                            .overlay(
                                RoundedRectangle(cornerRadius: 28)
                                    .stroke(Color.gray.opacity(0.2), lineWidth: 1)
                            )
                    )
                
                Button(action: {
                    // 日期选择器功能
                }) {
                    Image(systemName: "calendar")
                        .font(.system(size: 16))
                        .foregroundColor(.black)
                        .padding(.horizontal, 12)
                }
            }
        }
    }
}

// MARK: - 宠物类型选择器
struct PetTypeSelectionView: View {
    @Binding var selectedType: String
    private let petTypes = MetadataService.shared.petTypes
    
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Pet Type")
                .font(.headline)
                .fontWeight(.medium)
                .foregroundColor(.black)
            
            HStack(spacing: 16) {
                ForEach(petTypes, id: \.value) { petType in
                    Button(action: {
                        selectedType = petType.value
                    }) {
                        Text(petType.label)
                            .font(.body)
                            .fontWeight(.medium)
                            .foregroundColor(selectedType == petType.value ? .white : .black)
                            .frame(maxWidth: .infinity)
                            .frame(height: 44)
                            .background(
                                RoundedRectangle(cornerRadius: 22)
                                    .fill(selectedType == petType.value ? Color.orange : Color.gray.opacity(0.1))
                            )
                    }
                }
            }
        }
    }
}

// MARK: - 性别选择器
struct GenderSelectionView: View {
    @Binding var selectedGender: String
    private let genders = MetadataService.shared.genders
    
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Gender")
                .font(.headline)
                .fontWeight(.medium)
                .foregroundColor(.black)
            
            HStack(spacing: 16) {
                ForEach(genders, id: \.value) { gender in
                    Button(action: {
                        selectedGender = gender.value
                    }) {
                        Text(gender.label)
                            .font(.body)
                            .fontWeight(.medium)
                            .foregroundColor(selectedGender == gender.value ? .white : .black)
                            .frame(maxWidth: .infinity)
                            .frame(height: 44)
                            .background(
                                RoundedRectangle(cornerRadius: 22)
                                    .fill(selectedGender == gender.value ? Color.orange : Color.gray.opacity(0.1))
                            )
                    }
                }
            }
        }
    }
}

// MARK: - 绝育状态选择器
struct SterilizationSelectionView: View {
    @Binding var isSterilized: Bool
    
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Sterilization Status")
                .font(.headline)
                .fontWeight(.medium)
                .foregroundColor(.black)
            
            HStack(spacing: 16) {
                Button(action: {
                    isSterilized = true
                }) {
                    Text("已绝育")
                        .font(.body)
                        .fontWeight(.medium)
                        .foregroundColor(isSterilized ? .white : .black)
                        .frame(maxWidth: .infinity)
                        .frame(height: 44)
                        .background(
                            RoundedRectangle(cornerRadius: 22)
                                .fill(isSterilized ? Color.orange : Color.gray.opacity(0.1))
                        )
                }
                
                Button(action: {
                    isSterilized = false
                }) {
                    Text("未绝育")
                        .font(.body)
                        .fontWeight(.medium)
                        .foregroundColor(!isSterilized ? .white : .black)
                        .frame(maxWidth: .infinity)
                        .frame(height: 44)
                        .background(
                            RoundedRectangle(cornerRadius: 22)
                                .fill(!isSterilized ? Color.orange : Color.gray.opacity(0.1))
                        )
                }
            }
        }
    }
}

#Preview {
    EditPetProfileView()
}
